package com.kyra.catalogsrv.core.application.services.retrieval;

import static com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalMixin.createBookDraftSample;
import static com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalMixin.createGoogleVolumeSample;
import static com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalMixin.createHardcoverBookSample;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.kyra.catalogsrv.core.application.services.catalog.CatalogService;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookDraftMapperImpl;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.google.GoogleBooksRetrievalPlugin;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.hardcover.HardcoverRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClient;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIClient;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.BookDraftsRepository;
import com.kyra.catalogsrv.testutils.testcontainers.ElasticsearchMixin;
import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.elasticsearch.DataElasticsearchTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataElasticsearchTest
@TestPropertySource(properties = {
    "kyra.config.book-retrieval.max-book-drafts-batch-size=3"
})
@Import({BookRetrievalServiceImpl.class,
    BookRetrievalConfigProperties.class,
    BookRetrievalPluginFactory.class,
    GoogleBooksRetrievalPlugin.class,
    HardcoverRetrievalPlugin.class,
    BookDraftMapperImpl.class,
})
@ActiveProfiles({"test"})
class BookRetrievalServiceImplTest implements ElasticsearchMixin {

  @MockitoBean
  private GoogleBooksAPIClient googleBooksAPIClient;

  @MockitoBean
  private HardcoverAPIClient hardcoverAPIClient;

  @MockitoBean
  private CatalogService catalogService;

  @Autowired
  private BookRetrievalService retrievalService;

  @Autowired
  private BookDraftsRepository bookDraftsRepository;

  @Autowired
  private ElasticsearchOperations elasticsearchOperations;

  @Resource
  private ResourceLoader resourceLoader;

  @BeforeEach
  void setUp() throws IOException {

    IndexOperations indexOps = elasticsearchOperations.indexOps(BookDraft.class);

    String mapping = resourceLoader.getResource(
            "classpath:elasticsearch/book-drafts-index.json")
        .getContentAsString(StandardCharsets.UTF_8);

    // Reset index for each test
    indexOps.delete();
    indexOps.create();
    indexOps.putMapping(Document.parse(mapping));

  }


  @Test
  void retrieveDraftByISBN_Ok() {

    String isbn = "9781111111111";
    String googleTitle = "Google Books Title";
    String hardcoverTitle = "Hardcover Title";
    GoogleVolumeDto googleVolume = createGoogleVolumeSample(isbn, googleTitle);
    HardcoverBookDto hardcoverBook = createHardcoverBookSample(isbn, hardcoverTitle);

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(
        List.of(googleVolume));
    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenReturn(
        List.of(hardcoverBook));

    // Validate results
    List<BookDraft> results = retrievalService.byISBN(isbn);
    assertEquals(2, results.size());

    BookDraft googleDraft = results.stream()
        .filter(d -> BookSourcePlugin.GOOGLE == d.getSource())
        .findFirst()
        .orElseThrow();
    assertEquals(googleTitle, googleDraft.getBook().getTitle());
    assertEquals(isbn, googleDraft.getBook().getIsbn());

    BookDraft hardcoverDraft = results.stream()
        .filter(d -> BookSourcePlugin.HARDCOVER == d.getSource())
        .findFirst()
        .orElseThrow();
    assertEquals(hardcoverTitle, hardcoverDraft.getBook().getTitle());
    assertEquals(isbn, hardcoverDraft.getBook().getIsbn());

  }

  @Test
  void retrieveDraftByISBN_PluginError() {

    String isbn = "9781111111111";
    String googleTitle = "Google Books Title";
    GoogleVolumeDto googleVolume = createGoogleVolumeSample(isbn, googleTitle);

    // Test 1 request failing
    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(
        List.of(googleVolume));
    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenThrow(
        new RuntimeException("Hardcover API Error"));

    List<BookDraft> results = retrievalService.byISBN(isbn);
    assertEquals(1, results.size());

    BookDraft draft = results.get(0);
    assertEquals(BookSourcePlugin.GOOGLE, draft.getSource());
    assertEquals(googleTitle, draft.getBook().getTitle());
    assertEquals(isbn, draft.getBook().getIsbn());

    // Test all request failing
    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenThrow(
        new RuntimeException("Google Books API Error"));

    results = retrievalService.byISBN(isbn);
    assertThat(results).hasSize(0);

  }

  @Test
  void retrieveDraftByTitle_Ok() {

    String googleTitle = "Google Books Title";
    String hardcoverTitle = "Hardcover Title";
    GoogleVolumeDto googleVolume = createGoogleVolumeSample("9781111111111", googleTitle);
    HardcoverBookDto hardcoverBook = createHardcoverBookSample("9782222222222", hardcoverTitle);

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(
        List.of(googleVolume));
    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenReturn(
        List.of(hardcoverBook));

    List<BookDraft> results = retrievalService.byTitle("Title");
    assertEquals(2, results.size());

    BookDraft googleDraft = results.stream()
        .filter(d -> BookSourcePlugin.GOOGLE == d.getSource())
        .findFirst()
        .orElseThrow();
    assertEquals(googleTitle, googleDraft.getBook().getTitle());

    BookDraft hardcoverDraft = results.stream()
        .filter(d -> BookSourcePlugin.HARDCOVER == d.getSource())
        .findFirst()
        .orElseThrow();
    assertEquals(hardcoverTitle, hardcoverDraft.getBook().getTitle());

  }

  @Test
  void retrieveDraftByTitle_PluginError() {

    String hardcoverTitle = "Hardcover Title";
    HardcoverBookDto hardcoverBook = createHardcoverBookSample("9782222222222", hardcoverTitle);

    // Test 1 request failing
    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenThrow(
        new RuntimeException("Google API Error"));
    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenReturn(
        List.of(hardcoverBook));

    List<BookDraft> results = retrievalService.byTitle("Title");
    assertEquals(1, results.size());

    BookDraft draft = results.get(0);
    assertEquals(BookSourcePlugin.HARDCOVER, draft.getSource());
    assertEquals(hardcoverTitle, draft.getBook().getTitle());

    // Test all request failing
    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenThrow(
        new RuntimeException("Hardcover API Error"));

    results = retrievalService.byTitle("Title");
    assertThat(results).hasSize(0);
  }

  @Test
  void searchDrafts_Ok() {
    String isbn1 = "9781111111111";
    BookDraft draft1 = createBookDraftSample("9781111111111", "Title 1");
    draft1.setTimestamp(OffsetDateTime.now().minusHours(1));

    String isbn2 = "9782222222222";
    BookDraft draft2 = createBookDraftSample("9782222222222", "Title 2");
    draft2.setTimestamp(OffsetDateTime.now().minusMinutes(1));

    String isbn3 = "9783333333333";
    BookDraft draft3 = createBookDraftSample("9783333333333", "Title 3");
    draft3.setTimestamp(OffsetDateTime.now().minusSeconds(1));

    bookDraftsRepository.save(draft1);
    bookDraftsRepository.save(draft2);
    bookDraftsRepository.save(draft3);

    // Validate results
    PageResult<BookDraft> result = retrievalService.searchDrafts(PageRequest.of(0, 10));

    assertEquals(3, result.getItems().size());
    assertIterableEquals(List.of(isbn3, isbn2, isbn1),
        result.getItems().stream().map(BookDraft::getBook).map(Book::getIsbn).toList());

    // Validate pagination & sorting
    result = retrievalService.searchDrafts(PageRequest.of(0, 2));
    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalPages());
    assertEquals(3, result.getTotalElements());
    assertEquals(isbn3, result.getItems().get(0).getBook().getIsbn());
    assertEquals(isbn2, result.getItems().get(1).getBook().getIsbn());

  }

  @Test
  void discardDrafts_Ok() throws Exception {

    String isbn1 = "9781111111111";
    BookDraft draft1 = createBookDraftSample(isbn1, "Title 1");
    String isbn2 = "9782222222222";
    BookDraft draft2 = createBookDraftSample(isbn2, "Title 2");
    String isbn3 = "9783333333333";
    BookDraft draft3 = createBookDraftSample(isbn3, "Title 3");

    draft1 = bookDraftsRepository.save(draft1);
    draft2 = bookDraftsRepository.save(draft2);
    bookDraftsRepository.save(draft3);

    List<String> discarded = retrievalService.discardDrafts(
        List.of(draft1.getId(), draft2.getId(), "non-existing-id"));

    assertEquals(2, discarded.size());
    assertTrue(List.of(isbn1, isbn2).containsAll(discarded));

    assertThat(bookDraftsRepository.findById(draft1.getId())).isEmpty();
    assertThat(bookDraftsRepository.findById(draft2.getId())).isEmpty();
    assertThat(bookDraftsRepository.findById(draft3.getId())).isPresent();

  }


  @Test
  void discardDrafts_BatchLimitException() {
    assertThrows(BatchLimitExceededException.class, () ->
        retrievalService.discardDrafts(List.of("draft-1", "draft-2", "draft-3", "draft-4")));
  }

  @Test
  void completeDrafts_Ok() throws BatchLimitExceededException {

    String isbn1 = "9781111111111";
    BookDraft draft1 = createBookDraftSample(isbn1, "Title 1");
    String isbn2 = "9782222222222";
    BookDraft draft2 = createBookDraftSample(isbn2, "Title 2");
    String isbn3 = "9783333333333";
    BookDraft draft3 = createBookDraftSample(isbn3, "Title 3");

    bookDraftsRepository.save(draft1);
    draft2 = bookDraftsRepository.save(draft2);
    draft3 = bookDraftsRepository.save(draft3);

    when(catalogService.addBooks(any(List.class)))
        .thenReturn(List.of(
            Book.builder().isbn(isbn2).build(),
            Book.builder().isbn(isbn3).build()));

    List<String> completed = retrievalService.completeDrafts(
        List.of(draft2.getId(), draft3.getId(), "non-existing-id"));

    assertEquals(2, completed.size());
    assertTrue(List.of(isbn2, isbn3).containsAll(completed));

    assertThat(bookDraftsRepository.findById(draft1.getId())).isPresent();
    assertThat(bookDraftsRepository.findById(draft2.getId())).isEmpty();
    assertThat(bookDraftsRepository.findById(draft3.getId())).isEmpty();


  }

  @Test
  void completeDrafts_BatchLimitException() throws BatchLimitExceededException {

    when(catalogService.addBooks(any(List.class))).thenThrow(new BatchLimitExceededException(4));

    assertThrows(BatchLimitExceededException.class, () ->
        retrievalService.completeDrafts(
            List.of("draft-1", "draft-2", "draft-3", "draft-4", "draft-5")));
  }
}