package com.kyra.catalogsrv.core.application.services.retrieval;

import static com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalTaskMixin.createRetrievalTaskSample;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverBookQueryType;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.RetrievalTasksRepository;
import com.kyra.catalogsrv.testutils.testcontainers.PostgresSQLMixin;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataJpaTest
@Import({BookRetrievalTaskServiceImpl.class, RetrievalTasksActions.class})
@ActiveProfiles({"test", "test-postgres"})
class BookRetrievalTaskServiceImplTest implements PostgresSQLMixin {

  /* --- Unused mock beans --- */
  @MockitoBean
  private BookRetrievalPluginFactory pluginFactory;

  @MockitoBean
  private BookRetrievalRunnable runnable;

  @MockitoBean
  private Executor bookRetrievalExecutor;
  /* --- */

  @Autowired
  private RetrievalTasksRepository tasksRepository;

  @Autowired
  private BookRetrievalTaskService retrievalTaskService;

  @Test
  void getAllPluginSources() {
    List<String> sourcePlugins = retrievalTaskService.getPluginSources();
    Assertions.assertIterableEquals(List.of("GOOGLE", "HARDCOVER"), sourcePlugins);
  }

  @Test
  void getAllHardcoverQueryTypes() {
    List<String> queryTypes = retrievalTaskService.getHardcoverQueryTypes();
    Assertions.assertIterableEquals(List.of("AUTHOR", "DEFAULT", "GENRES", "TITLE"), queryTypes);
  }

  @Test
  void getTask_Ok() throws InstanceNotFoundException {

    // Validate get google plugin task
    RetrievalTask googleBooksTask = createRetrievalTaskSample(
        GoogleBooksSearchParams.builder()
            .title("Test title")
            .author("Mock author")
            .isbn("9781111111111")
            .subjects(List.of(Genre.FANTASY, Genre.ADVENTURE))
            .language(Locale.ENGLISH)
            .build()
    );
    googleBooksTask.setCreatedAt(OffsetDateTime.parse("2026-01-01T00:00:00Z"));

    googleBooksTask = tasksRepository.save(googleBooksTask);

    RetrievalTask retrievedTask = retrievalTaskService.getTask(googleBooksTask.getId());
    assertEquals(googleBooksTask.getId(), retrievedTask.getId());
    assertEquals(TaskStatus.REGISTERED, retrievedTask.getStatus());
    assertEquals(GoogleBooksSearchParams.class, retrievedTask.getParams().getClass());
    GoogleBooksSearchParams googleParams = (GoogleBooksSearchParams) retrievedTask.getParams();
    assertEquals("Test title", googleParams.getTitle());
    assertEquals("Mock author", googleParams.getAuthor());
    assertEquals("9781111111111", googleParams.getIsbn());
    assertIterableEquals(List.of(Genre.FANTASY, Genre.ADVENTURE), googleParams.getSubjects());
    assertEquals(Locale.ENGLISH, googleParams.getLanguage());
    assertEquals(0, retrievedTask.getTotalNewBooks());
    assertEquals(0, retrievedTask.getTotalRetrievedBooks());
    assertEquals(OffsetDateTime.parse("2026-01-01T00:00:00Z"), retrievedTask.getCreatedAt());
    assertNull(retrievedTask.getCompletedAt());

    // Validate get hardcover plugin task
    RetrievalTask hardcoverTask = createRetrievalTaskSample(
        HardcoverSearchParams.builder()
            .query("Test query")
            .queryType(List.of(HardcoverBookQueryType.DEFAULT, HardcoverBookQueryType.TITLE))
            .build()
    );
    hardcoverTask.setStatus(TaskStatus.COMPLETED);
    hardcoverTask.setTotalNewBooks(10);
    hardcoverTask.setTotalRetrievedBooks(20);
    hardcoverTask.setCreatedAt(OffsetDateTime.parse("2026-02-01T00:00:00Z"));
    hardcoverTask.setCompletedAt(OffsetDateTime.parse("2026-02-01T01:01:01Z"));

    hardcoverTask = tasksRepository.save(hardcoverTask);

    retrievedTask = retrievalTaskService.getTask(hardcoverTask.getId());
    assertEquals(hardcoverTask.getId(), retrievedTask.getId());
    assertEquals(TaskStatus.COMPLETED, retrievedTask.getStatus());
    assertEquals(HardcoverSearchParams.class, retrievedTask.getParams().getClass());
    HardcoverSearchParams hardcoverParams = (HardcoverSearchParams) retrievedTask.getParams();
    assertEquals("Test query", hardcoverParams.getQuery());
    assertIterableEquals(List.of(HardcoverBookQueryType.DEFAULT, HardcoverBookQueryType.TITLE),
        hardcoverParams.getQueryType());
    assertEquals(10, retrievedTask.getTotalNewBooks());
    assertEquals(20, retrievedTask.getTotalRetrievedBooks());
    assertEquals(OffsetDateTime.parse("2026-02-01T00:00:00Z"), retrievedTask.getCreatedAt());
    assertEquals(OffsetDateTime.parse("2026-02-01T01:01:01Z"), retrievedTask.getCompletedAt());

  }

  @Test
  void getTask_NotFound() {
    assertThrows(InstanceNotFoundException.class,
        () -> retrievalTaskService.getTask("non-existent-id"));
  }


  @Test
  void getTasks_Ok() {

    OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
    PluginSearchParams params = GoogleBooksSearchParams.builder().author("Mock author").build();

    RetrievalTask task1 = createRetrievalTaskSample(params);
    task1.setStatus(TaskStatus.COMPLETED);
    task1.setCreatedAt(now.minusHours(2));
    task1.setCompletedAt(now.minusHours(1));
    task1 = tasksRepository.save(task1);

    RetrievalTask task2 = createRetrievalTaskSample(params);
    task2.setStatus(TaskStatus.CANCELED);
    task2.setCreatedAt(now.minusHours(1));
    task1.setCompletedAt(now.minusHours(1));
    task2 = tasksRepository.save(task2);

    RetrievalTask task3 = createRetrievalTaskSample(params);
    task3.setStatus(TaskStatus.IN_PROGRESS);
    task3.setCreatedAt(now.minusMinutes(5));
    task3 = tasksRepository.save(task3);

    // Validate results and ordering
    PageResult<RetrievalTask> result = retrievalTaskService.getTasks(PageRequest.of(0, 10));
    assertEquals(3, result.getItems().size());
    assertEquals(3, result.getTotalElements());
    assertEquals(1, result.getTotalPages());
    assertEquals(task3, result.getItems().get(0));
    assertEquals(task2, result.getItems().get(1));
    assertEquals(task1, result.getItems().get(2));

    // Validate pagination
    result = retrievalTaskService.getTasks(PageRequest.of(1, 1));
    assertEquals(1, result.getItems().size());
    assertEquals(3, result.getTotalElements());
    assertEquals(3, result.getTotalPages());
    assertEquals(task2, result.getItems().get(0));

    // Validate empty results
    result = retrievalTaskService.getTasks(PageRequest.of(4, 10));
    assertEquals(0, result.getItems().size());

  }

  @Test
  void getActiveTasks_Ok() {
    OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
    PluginSearchParams params = GoogleBooksSearchParams.builder().author("Mock author").build();

    RetrievalTask task1 = createRetrievalTaskSample(params);
    task1.setStatus(TaskStatus.COMPLETED);
    task1.setCreatedAt(now.minusHours(2));
    task1.setCompletedAt(now.minusHours(1));
    tasksRepository.save(task1);

    // In-progress task
    RetrievalTask task2 = createRetrievalTaskSample(params);
    task2.setStatus(TaskStatus.IN_PROGRESS);
    task2.setCreatedAt(now.minusHours(1));
    task2 = tasksRepository.save(task2);

    // New registered
    RetrievalTask task3 = createRetrievalTaskSample(params);
    task3.setStatus(TaskStatus.REGISTERED);
    task3.setCreatedAt(now.minusMinutes(5));
    task3 = tasksRepository.save(task3);

    // Validate results and ordering
    PageResult<RetrievalTask> result = retrievalTaskService.getActiveTasks(PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertEquals(1, result.getTotalPages());
    assertEquals(task3, result.getItems().get(0));
    assertEquals(task2, result.getItems().get(1));

    // Validate pagination
    result = retrievalTaskService.getActiveTasks(PageRequest.of(1, 1));
    assertEquals(1, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertEquals(2, result.getTotalPages());
    assertEquals(task2, result.getItems().get(0));

  }

  @Test
  void getRecentCompletedTasks_Ok() {

    OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
    PluginSearchParams params = GoogleBooksSearchParams.builder().author("Mock author").build();

    // Completed task - 1 day ago
    RetrievalTask task1 = createRetrievalTaskSample(params);
    task1.setStatus(TaskStatus.COMPLETED);
    task1.setCreatedAt(now.minusDays(1));
    task1.setCompletedAt(now.minusHours(20));
    task1 = tasksRepository.save(task1);

    // Failed task - 1 hour ago
    RetrievalTask task2 = createRetrievalTaskSample(params);
    task2.setStatus(TaskStatus.FAILED);
    task2.setCreatedAt(now.minusHours(1));
    task2.setCompletedAt(now.minusHours(1));
    task2 = tasksRepository.save(task2);

    // Canceled task - 30 minutes ago
    RetrievalTask task3 = createRetrievalTaskSample(params);
    task3.setStatus(TaskStatus.CANCELED);
    task3.setCreatedAt(now.minusMinutes(30));
    task3.setCompletedAt(now.minusMinutes(10));
    task3 = tasksRepository.save(task3);

    // In-progress task - 1 minute ago
    RetrievalTask task4 = createRetrievalTaskSample(params);
    task4.setStatus(TaskStatus.IN_PROGRESS);
    task4.setCreatedAt(now.minusMinutes(1));
    tasksRepository.save(task4);

    // New registered - 5 minutes ago
    RetrievalTask task5 = createRetrievalTaskSample(params);
    task5.setStatus(TaskStatus.REGISTERED);
    task5.setCreatedAt(now.minusMinutes(5));
    tasksRepository.save(task3);

    // Recently completed - Last 5 hours
    PageResult<RetrievalTask> result = retrievalTaskService.getRecentCompletedTasks(
        Duration.ofHours(5), PageRequest.of(0, 10));
    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertEquals(1, result.getTotalPages());
    assertEquals(task3, result.getItems().get(0));
    assertEquals(task2, result.getItems().get(1));

    // Recently completed - Last 2 days
    result = retrievalTaskService.getRecentCompletedTasks(Duration.ofDays(2),
        PageRequest.of(0, 10));
    assertEquals(3, result.getItems().size());
    assertEquals(3, result.getTotalElements());
    assertEquals(1, result.getTotalPages());
    assertEquals(task3, result.getItems().get(0));
    assertEquals(task2, result.getItems().get(1));
    assertEquals(task1, result.getItems().get(2));

    // Recently completed - Last 2 days & pagination
    result = retrievalTaskService.getRecentCompletedTasks(Duration.ofDays(2), PageRequest.of(1, 2));
    assertEquals(1, result.getItems().size());
    assertEquals(3, result.getTotalElements());
    assertEquals(2, result.getTotalPages());
    assertEquals(task1, result.getItems().get(0));

  }

  @Test
  void cancelTask_Ok() throws Exception {

    // Validate get google plugin task
    RetrievalTask task = createRetrievalTaskSample(
        GoogleBooksSearchParams.builder()
            .title("Test title")
            .author("Mock author")
            .isbn("9781111111111")
            .subjects(List.of(Genre.FANTASY, Genre.ADVENTURE))
            .language(Locale.ENGLISH)
            .build()
    );
    task.setStatus(TaskStatus.IN_PROGRESS);
    task = tasksRepository.save(task);

    // Validate cancel task
    task = retrievalTaskService.cancelTask(task.getId());
    assertEquals(TaskStatus.CANCELED, task.getStatus());

  }

  @Test
  void cancelTask_NotFound() {
    assertThrows(InstanceNotFoundException.class,
        () -> retrievalTaskService.cancelTask("non-existent-id"));
  }

  @Test
  void cancelTask_UnsupportedOperationException() {

    // Validate get google plugin task
    RetrievalTask task = createRetrievalTaskSample(
        GoogleBooksSearchParams.builder()
            .title("Test title")
            .author("Mock author")
            .isbn("9781111111111")
            .subjects(List.of(Genre.FANTASY, Genre.ADVENTURE))
            .language(Locale.ENGLISH)
            .build()
    );
    task.setStatus(TaskStatus.CANCELED);
    task = tasksRepository.save(task);

    // Validate already canceled task throws exception
    String taskId = task.getId();
    assertThrows(UnsupportedOperationException.class,
        () -> retrievalTaskService.cancelTask(taskId));
  }

}