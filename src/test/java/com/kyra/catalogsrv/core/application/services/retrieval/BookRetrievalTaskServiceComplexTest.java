package com.kyra.catalogsrv.core.application.services.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kyra.catalogsrv.core.application.services.catalog.CatalogService;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.google.GoogleBooksRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnsupportedRetrievalParamsException;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClient;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.BookDraftsRepository;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.RetrievalTasksRepository;
import com.kyra.catalogsrv.testutils.testcontainers.ElasticsearchMixin;
import com.kyra.catalogsrv.testutils.testcontainers.PostgresSQLMixin;
import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(
    properties = {
        "spring.main.allow-bean-definition-overriding=true",
        "kyra.config.book-retrieval.google-page-size=5",            // Get 5 books per page
        "kyra.config.book-retrieval.hardcover-page-size=5",         // Get 5 books per page
        "kyra.config.book-retrieval.max-single-task-batch-size=20", // Max 20 books per task
        "kyra.config.book-retrieval.max-single-task-errors=2"       // Max 2 errors per task
    }
)
@Transactional
@ActiveProfiles({"test", "test-postgres"})
class BookRetrievalTaskServiceComplexTest implements ElasticsearchMixin, PostgresSQLMixin {

  @MockitoBean
  private GoogleBooksAPIClient googleBooksAPIClient;

  @MockitoSpyBean
  private GoogleBooksRetrievalPlugin googlePlugin;

  @MockitoSpyBean
  private RetrievalTasksRepository retrievalTasksRepository;

  @Autowired
  private BookRetrievalTaskService retrievalTaskService;

  @Autowired
  private CatalogService catalogService;

  @Autowired
  private BookDraftsRepository bookDraftsRepository;

  @Autowired
  private ElasticsearchOperations elasticsearchOperations;

  @Resource
  private ResourceLoader resourceLoader;

  /**
   * Override the executor 'bookRetrievalExecutor' to run synchronously within this test.
   */
  @TestConfiguration
  public static class SyncExecutorConfig {

    @Bean("bookRetrievalExecutor")
    public Executor bookRetrievalExecutor() {
      return Runnable::run;
    }

  }

  @BeforeEach
  void setUp() throws IOException {
    IndexOperations bookIndexOps = elasticsearchOperations.indexOps(Book.class);
    IndexOperations draftsIndexOps = elasticsearchOperations.indexOps(BookDraft.class);

    String bookMapping = resourceLoader.getResource("classpath:elasticsearch/catalog-index.json")
        .getContentAsString(StandardCharsets.UTF_8);

    String bookDraftMapping = resourceLoader.getResource(
            "classpath:elasticsearch/book-drafts-index.json")
        .getContentAsString(StandardCharsets.UTF_8);

    // Reset index for each test
    bookIndexOps.delete();
    bookIndexOps.create();
    bookIndexOps.putMapping(Document.parse(bookMapping));

    draftsIndexOps.delete();
    draftsIndexOps.create();
    draftsIndexOps.putMapping(Document.parse(bookDraftMapping));
  }

  @Test
  void triggerTask_Ok() throws Exception {

    // Creates 20 drafts
    List<BookDraft> drafts = IntStream.range(0, 20)
        .mapToObj(BookRetrievalTaskMixin::createBookDraftSample)
        .toList();

    doReturn(drafts.subList(0, 5)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(0));
    doReturn(drafts.subList(5, 10)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(1));
    doReturn(drafts.subList(10, 15)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(2));
    doReturn(drafts.subList(15, 20)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(3));

    RetrievalTask task = retrievalTaskService.triggerTask(BookSourcePlugin.GOOGLE,
        GoogleBooksSearchParams.builder().build());

    verify(googlePlugin, times(4))
        .findBooks(any(GoogleBooksSearchParams.class), anyInt());

    // Fetch the task state
    task = retrievalTaskService.getTask(task.getId());
    assertEquals(TaskStatus.COMPLETED, task.getStatus());
    assertEquals(20, task.getTotalRetrievedBooks());
    assertEquals(20, task.getTotalNewBooks());

    // Verify that we stored exactly 20 drafts in BookDraftsRepository
    assertEquals(20, bookDraftsRepository.count());

  }

  @Test
  void triggerTask_SpecialCases() throws Exception {

    // Creates 20 drafts
    List<BookDraft> drafts = IntStream.range(0, 25)
        .mapToObj(BookRetrievalTaskMixin::createBookDraftSample)
        .toList();

    // Special condition 1 - Draft with no ISBN
    drafts.get(0).getBook().setIsbn(null);
    // Special condition 2 - One of the books exists in the catalog
    catalogService.addBook(drafts.get(1).getBook());

    doReturn(drafts.subList(0, 5)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(0));
    doReturn(drafts.subList(5, 10)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(1));
    doReturn(drafts.subList(10, 15)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(2));
    doReturn(drafts.subList(15, 20)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(3));
    doReturn(drafts.subList(20, 25)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(4));

    RetrievalTask task = retrievalTaskService.triggerTask(BookSourcePlugin.GOOGLE,
        GoogleBooksSearchParams.builder().build());

    verify(googlePlugin, times(5)).findBooks(any(GoogleBooksSearchParams.class), anyInt());

    // Fetch the task state
    task = retrievalTaskService.getTask(task.getId());
    assertEquals(TaskStatus.COMPLETED, task.getStatus());
    assertEquals(20, task.getTotalRetrievedBooks());
    assertEquals(19, task.getTotalNewBooks());

  }

  @Test
  void triggerTask_StopWhenNoResults() throws Exception {

    // Creates 20 drafts
    List<BookDraft> drafts = IntStream.range(0, 7)
        .mapToObj(BookRetrievalTaskMixin::createBookDraftSample)
        .toList();

    doReturn(drafts.subList(0, 5)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(0));
    doReturn(drafts.subList(5, 7)).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(1));
    doReturn(List.of()).when(googlePlugin)
        .findBooks(any(GoogleBooksSearchParams.class), eq(2));

    RetrievalTask task = retrievalTaskService.triggerTask(BookSourcePlugin.GOOGLE,
        GoogleBooksSearchParams.builder().build());

    verify(googlePlugin, times(3)).findBooks(any(GoogleBooksSearchParams.class), anyInt());

    // Fetch the task state
    task = retrievalTaskService.getTask(task.getId());
    assertEquals(TaskStatus.COMPLETED, task.getStatus());
    assertEquals(7, task.getTotalRetrievedBooks());
    assertEquals(7, task.getTotalNewBooks());

  }

  @Test
  void triggerTask_UnsupportedRetrievalParamsException() {

    assertThrows(UnsupportedRetrievalParamsException.class, () ->
        retrievalTaskService.triggerTask(BookSourcePlugin.GOOGLE,
            HardcoverSearchParams.builder().build())
    );

    assertThrows(UnsupportedRetrievalParamsException.class, () ->
        retrievalTaskService.triggerTask(BookSourcePlugin.HARDCOVER,
            GoogleBooksSearchParams.builder().build())
    );

  }

  @Test
  void triggerTask_FailedExecution() throws Exception {

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class)))
        .thenThrow(new RuntimeException("Google Books API Error"));

    RetrievalTask task = retrievalTaskService.triggerTask(BookSourcePlugin.GOOGLE,
        GoogleBooksSearchParams.builder().build());

    verify(googlePlugin, times(3))
        .findBooks(any(GoogleBooksSearchParams.class), anyInt());

    task = retrievalTaskService.getTask(task.getId());

    assertEquals(TaskStatus.FAILED, task.getStatus());
  }


  @Test
  void triggerTask_CancelledMidFlight() throws Exception {

    doReturn(true).when(retrievalTasksRepository)
        .existsByIdAndStatus(anyString(), eq(TaskStatus.CANCELED));

    RetrievalTask task = retrievalTaskService.triggerTask(BookSourcePlugin.GOOGLE,
        GoogleBooksSearchParams.builder().build());

    // Fetch the task state
    task = retrievalTaskService.getTask(task.getId());
    assertEquals(0, task.getTotalRetrievedBooks());
    assertEquals(0, task.getTotalNewBooks());

    // The state should be CANCELED, but we mock the 'existsByIdAndStatus' method. We check
    // it keeps the previous state IN_PROGRESS to verify it preserves the current state.
    // - Prod scenario:       reads CANCELED from the database, and it keeps that state.
    // - Current scenario:    reads IN_PROGRESS from the database, as the process started,
    //                        and it keeps that state.
    assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());

  }

}