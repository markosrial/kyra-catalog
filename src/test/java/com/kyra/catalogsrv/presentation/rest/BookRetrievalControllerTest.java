package com.kyra.catalogsrv.presentation.rest;

import static com.kyra.catalogsrv.presentation.rest.AuthorizationMixin.ADMIN;
import static com.kyra.catalogsrv.presentation.rest.AuthorizationMixin.USER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kyra.catalogsrv.configuration.MessageConfiguration;
import com.kyra.catalogsrv.configuration.security.NoOpSecurityConfig;
import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalService;
import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalTaskService;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverBookQueryType;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnsupportedRetrievalParamsException;
import com.kyra.catalogsrv.i18n.I18NEntityConstants;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.CatalogMapperImpl;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapperImpl;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.retrieval.BookRetrievalMapperImpl;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookRetrievalController.class)
@Import({CatalogMapperImpl.class, BookRetrievalMapperImpl.class, CommonMapperImpl.class,
    ErrorMapper.class, NoOpSecurityConfig.class, MessageConfiguration.class})
@ActiveProfiles("test")
class BookRetrievalControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private BookRetrievalTaskService taskService;

  @MockitoBean
  private BookRetrievalService retrievalService;

  @Test
  void getOptions_Ok() throws Exception {

    when(taskService.getPluginSources())
        .thenReturn(List.of("GOOGLE", "HARDCOVER"));
    when(taskService.getHardcoverQueryTypes())
        .thenReturn(List.of("AUTHORS", "DEFAULT", "GENRES", "TITLE"));

    mockMvc.perform(get("/api/v1/books-retrieval/options")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
                "pluginSources":[
                   "GOOGLE",
                   "HARDCOVER"
                ],
                "hardcoverQueryTypes":[
                   "AUTHORS",
                   "DEFAULT",
                   "GENRES",
                   "TITLE"
                ]
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/options")
            .with(USER))
        .andExpect(status().isOk());

  }

  @Test
  void getOptions_Unauthorized() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/options")
            .with(httpBasic("userx", "no-existent")))
        .andExpect(status().isUnauthorized());

  }

  @Test
  void searchTasks_Ok() throws Exception {

    PageResult<RetrievalTask> tasks = PageResult.<RetrievalTask>builder()
        .items(
            List.of(
                RetrievalTask.builder()
                    .id("task-id-1")
                    .status(TaskStatus.REGISTERED)
                    .params(GoogleBooksSearchParams.builder()
                        .isbn("9781111111111")
                        .title("Kings")
                        .author("Brandon Sanderson")
                        .subjects(List.of(Genre.FANTASY))
                        .language(Locale.ENGLISH)
                        .build())
                    .totalNewBooks(5)
                    .totalRetrievedBooks(10)
                    .createdAt(OffsetDateTime.parse("2025-01-03T13:30:00Z"))
                    .build(),
                RetrievalTask.builder()
                    .id("task-id-2")
                    .status(TaskStatus.IN_PROGRESS)
                    .params(HardcoverSearchParams.builder()
                        .query("Two Kings")
                        .queryType(
                            List.of(HardcoverBookQueryType.AUTHOR, HardcoverBookQueryType.TITLE))
                        .build())
                    .totalNewBooks(8)
                    .totalRetrievedBooks(20)
                    .createdAt(OffsetDateTime.parse("2025-01-02T14:30:00Z"))
                    .build(),
                RetrievalTask.builder()
                    .id("task-id-3")
                    .status(TaskStatus.FAILED)
                    .params(GoogleBooksSearchParams.builder().build())
                    .totalNewBooks(20)
                    .totalRetrievedBooks(20)
                    .createdAt(OffsetDateTime.parse("2025-01-02T10:20:00Z"))
                    .completedAt(OffsetDateTime.parse("2025-01-02T10:30:00Z"))
                    .errorMessage("This is an error message.")
                    .build(),
                RetrievalTask.builder()
                    .id("task-id-4")
                    .status(TaskStatus.COMPLETED)
                    .params(HardcoverSearchParams.builder().build())
                    .totalNewBooks(30)
                    .totalRetrievedBooks(30)
                    .createdAt(OffsetDateTime.parse("2025-01-01T09:30:00Z"))
                    .completedAt(OffsetDateTime.parse("2025-01-01T09:30:00Z"))
                    .build()
            )
        )
        .pageNumber(0)
        .pageSize(20)
        .totalElements(4)
        .totalPages(1)
        .build();

    when(taskService.getTasks(any(PageRequest.class))).thenReturn(tasks);

    mockMvc.perform(get("/api/v1/books-retrieval/tasks")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[
                  {
                     "id":"task-id-1",
                     "status":"REGISTERED",
                     "params":{
                        "source":"GOOGLE",
                        "params":{
                           "title":"Kings",
                           "author":"Brandon Sanderson",
                           "subjects":[
                              "FANTASY"
                           ],
                           "isbn":"9781111111111",
                           "language":"en"
                        }
                     },
                     "totalNewBooks":5,
                     "totalRetrievedBooks":10,
                     "createdAt":"2025-01-03T13:30:00Z"
                  },
                  {
                     "id":"task-id-2",
                     "status":"IN_PROGRESS",
                     "params":{
                        "source":"HARDCOVER",
                        "params":{
                           "query":"Two Kings",
                           "queryType":[
                              "AUTHOR",
                              "TITLE"
                           ]
                        }
                     },
                     "totalNewBooks":8,
                     "totalRetrievedBooks":20,
                     "createdAt":"2025-01-02T14:30:00Z"
                  },
                  {
                     "id":"task-id-3",
                     "status":"FAILED",
                     "params":{
                        "source":"GOOGLE",
                        "params":{
                           "subjects":[]
                        }
                     },
                     "totalNewBooks":20,
                     "totalRetrievedBooks":20,
                     "createdAt":"2025-01-02T10:20:00Z",
                     "completedAt":"2025-01-02T10:30:00Z"
                  },
                  {
                     "id":"task-id-4",
                     "status":"COMPLETED",
                     "params":{
                        "source":"HARDCOVER",
                        "params":{}
                     },
                     "totalNewBooks":30,
                     "totalRetrievedBooks":30,
                     "createdAt":"2025-01-01T09:30:00Z",
                     "completedAt":"2025-01-01T09:30:00Z"
                  }
               ],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":4,
               "totalPages":1
            }
            """));

    // Empty list
    when(taskService.getTasks(any(PageRequest.class)))
        .thenReturn(PageResult.<RetrievalTask>builder()
            .items(List.of())
            .totalElements(0)
            .totalPages(0)
            .pageNumber(0)
            .pageSize(20)
            .build());

    mockMvc.perform(get("/api/v1/books-retrieval/tasks")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));

  }

  @Test
  void searchTasks_Forbidden() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/tasks")
            .param("page", "0")
            .param("size", "20")
            .with(USER))
        .andExpect(status().isForbidden());

  }

  @Test
  void searchTasks_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/tasks")
            .param("page", "invalid")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'page': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
             }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/tasks")
            .param("page", "1")
            .param("size", "invalid")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'size': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/tasks")
            .param("page", "-1")
            .param("size", "0")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"searchTasks.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"searchTasks.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

  @Test
  void searchActiveTask_Ok() throws Exception {

    PageResult<RetrievalTask> tasks = PageResult.<RetrievalTask>builder()
        .items(List.of(
                RetrievalTask.builder()
                    .id("task-id-1")
                    .status(TaskStatus.IN_PROGRESS)
                    .params(GoogleBooksSearchParams.builder()
                        .title("Kings")
                        .build())
                    .totalNewBooks(5)
                    .totalRetrievedBooks(10)
                    .createdAt(OffsetDateTime.parse("2025-01-03T13:30:00Z"))
                    .build()
            )
        )
        .pageNumber(0)
        .pageSize(20)
        .totalElements(1)
        .totalPages(1)
        .build();

    when(taskService.getActiveTasks(any(PageRequest.class))).thenReturn(tasks);

    mockMvc.perform(get("/api/v1/books-retrieval/active-tasks")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[
                  {
                     "id":"task-id-1",
                     "status":"IN_PROGRESS",
                     "params":{
                        "source":"GOOGLE",
                        "params":{
                           "title":"Kings",
                           "subjects":[]
                        }
                     },
                     "totalNewBooks":5,
                     "totalRetrievedBooks":10,
                     "createdAt":"2025-01-03T13:30:00Z"
                  }
               ],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":1,
               "totalPages":1
            }
            """));

    // Empty list
    when(taskService.getActiveTasks(any(PageRequest.class)))
        .thenReturn(PageResult.<RetrievalTask>builder()
            .items(List.of())
            .totalElements(0)
            .totalPages(0)
            .pageNumber(0)
            .pageSize(20)
            .build());

    mockMvc.perform(get("/api/v1/books-retrieval/active-tasks")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));

  }

  @Test
  void searchActiveTasks_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/active-tasks")
            .param("page", "invalid")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'page': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
             }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/active-tasks")
            .param("page", "1")
            .param("size", "invalid")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'size': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/active-tasks")
            .param("page", "-1")
            .param("size", "0")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"searchActiveTasks.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"searchActiveTasks.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

  @Test
  void searchRecentFinishedTasks_Ok() throws Exception {

    PageResult<RetrievalTask> tasks = PageResult.<RetrievalTask>builder()
        .items(List.of(
                RetrievalTask.builder()
                    .id("task-id-1")
                    .status(TaskStatus.COMPLETED)
                    .params(GoogleBooksSearchParams.builder()
                        .title("Kings")
                        .build())
                    .totalNewBooks(5)
                    .totalRetrievedBooks(10)
                    .createdAt(OffsetDateTime.parse("2025-01-03T13:30:00Z"))
                    .completedAt(OffsetDateTime.parse("2025-01-03T13:40:00Z"))
                    .build()
            )
        )
        .pageNumber(0)
        .pageSize(20)
        .totalElements(1)
        .totalPages(1)
        .build();

    when(taskService.getRecentCompletedTasks(eq(Duration.ofHours(5)),
        any(PageRequest.class))).thenReturn(tasks);

    mockMvc.perform(get("/api/v1/books-retrieval/recent-finished-tasks")
            .param("hoursBack", "5")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
             {
               "items":[
                  {
                     "id":"task-id-1",
                     "status":"COMPLETED",
                     "params":{
                        "source":"GOOGLE",
                        "params":{
                           "title":"Kings",
                           "subjects":[]
                        }
                     },
                     "totalNewBooks":5,
                     "totalRetrievedBooks":10,
                     "createdAt":"2025-01-03T13:30:00Z",
                     "completedAt":"2025-01-03T13:40:00Z"
                  }
               ],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":1,
               "totalPages":1
            }
            """));

    // Empty list
    when(taskService.getRecentCompletedTasks(eq(Duration.ofHours(5)), any(PageRequest.class)))
        .thenReturn(PageResult.<RetrievalTask>builder()
            .items(List.of())
            .totalElements(0)
            .totalPages(0)
            .pageNumber(0)
            .pageSize(20)
            .build());

    mockMvc.perform(get("/api/v1/books-retrieval/recent-finished-tasks")
            .param("hoursBack", "5")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));


  }

  @Test
  void searchRecentFinishedTasks_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/recent-finished-tasks")
            .param("hoursBack", "invalid")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "error":"Method parameter 'hoursBack': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/recent-finished-tasks")
            .param("hoursBack", "5")
            .param("page", "invalid")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'page': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/recent-finished-tasks")
            .param("hoursBack", "5")
            .param("page", "1")
            .param("size", "invalid")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'size': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/recent-finished-tasks")
            .param("hoursBack", "0")
            .param("page", "-1")
            .param("size", "0")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"searchRecentFinishedTasks.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"searchRecentFinishedTasks.hoursBack",
                     "message":"must be greater than 0"
                  },
                  {
                     "field":"searchRecentFinishedTasks.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

  @Test
  void getTaskDetails_Ok() throws Exception {

    RetrievalTask task = RetrievalTask.builder()
        .id("task-id-1")
        .status(TaskStatus.REGISTERED)
        .params(GoogleBooksSearchParams.builder()
            .title("Kings")
            .build())
        .totalNewBooks(5)
        .totalRetrievedBooks(10)
        .createdAt(OffsetDateTime.parse("2025-01-03T13:30:00Z"))
        .build();

    when(taskService.getTask(eq("task-id-1"))).thenReturn(task);

    mockMvc.perform(get("/api/v1/books-retrieval/tasks/task-id-1")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "id":"task-id-1",
               "status":"REGISTERED",
               "params":{
                  "source":"GOOGLE",
                  "params":{
                     "title":"Kings",
                     "subjects":[]
                  }
               },
               "totalNewBooks":5,
               "totalRetrievedBooks":10,
               "createdAt":"2025-01-03T13:30:00Z"
            }
            """));
  }

  @Test
  void getTaskDetails_NotFound() throws Exception {

    when(taskService.getTask(eq("task-id-1")))
        .thenThrow(new InstanceNotFoundException(I18NEntityConstants.RETRIEVAL_TASK, "task-id-1"));

    mockMvc.perform(get("/api/v1/books-retrieval/tasks/task-id-1")
            .with(ADMIN))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
              "error":"No Retrieval task found with key 'task-id-1'"
            }
            """));
  }

  @Test
  void cancelTask_Ok() throws Exception {

    RetrievalTask task = RetrievalTask.builder()
        .id("task-id-1")
        .status(TaskStatus.CANCELED)
        .params(GoogleBooksSearchParams.builder()
            .title("Kings")
            .build())
        .totalNewBooks(5)
        .totalRetrievedBooks(10)
        .createdAt(OffsetDateTime.parse("2025-01-03T13:30:00Z"))
        .completedAt(OffsetDateTime.parse("2025-01-03T13:31:00Z"))
        .build();

    when(taskService.cancelTask(eq("task-id-1"))).thenReturn(task);

    mockMvc.perform(put("/api/v1/books-retrieval/tasks/task-id-1/cancel")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "id":"task-id-1",
               "status":"CANCELED",
               "params":{
                  "source":"GOOGLE",
                  "params":{
                     "title":"Kings",
                     "subjects":[]
                  }
               },
               "totalNewBooks":5,
               "totalRetrievedBooks":10,
               "createdAt":"2025-01-03T13:30:00Z",
               "completedAt":"2025-01-03T13:31:00Z"
            }
            """));
  }

  @Test
  void cancelTask_NotFound() throws Exception {

    when(taskService.cancelTask(eq("task-id-1")))
        .thenThrow(new InstanceNotFoundException(I18NEntityConstants.RETRIEVAL_TASK, "task-id-1"));

    mockMvc.perform(put("/api/v1/books-retrieval/tasks/task-id-1/cancel")
            .with(ADMIN))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
              "error":"No Retrieval task found with key 'task-id-1'"
            }
            """));
  }

  @Test
  void cancelTask_UnprocessableEntity() throws Exception {

    when(taskService.cancelTask(eq("task-id-1")))
        .thenThrow(new UnsupportedOperationException());

    mockMvc.perform(put("/api/v1/books-retrieval/tasks/task-id-1/cancel")
            .with(ADMIN))
        .andExpect(status().isUnprocessableEntity())
        .andExpect(content().json("""
            {
              "error": "Unprocessable operation"
            }
            """));
  }

  @Test
  void triggerTask_Ok() throws Exception {

    RetrievalTask task = RetrievalTask.builder()
        .id("task-id-1")
        .status(TaskStatus.REGISTERED)
        .params(GoogleBooksSearchParams.builder()
            .title("Kings")
            .build())
        .totalNewBooks(0)
        .totalRetrievedBooks(0)
        .createdAt(OffsetDateTime.parse("2025-01-03T13:30:00Z"))
        .build();

    when(taskService.triggerTask(eq(BookSourcePlugin.GOOGLE), any(GoogleBooksSearchParams.class)))
        .thenReturn(task);

    mockMvc.perform(post("/api/v1/books-retrieval/tasks/trigger-retrieval")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "source": "GOOGLE",
                  "params":{
                     "title":"Kings",
                     "author":"Brandon Sanderson",
                     "subjects":["FANTASY", "WAR"],
                     "isbn":"9781111111111",
                     "language":"en"
                  }
                }
                """)
            .with(ADMIN))
        .andExpect(status().isCreated())
        .andExpect(content().json("""
            {
               "id":"task-id-1",
               "status":"REGISTERED",
               "params":{
                  "source":"GOOGLE",
                  "params":{
                     "title":"Kings",
                     "subjects":[]
                  }
               },
               "totalNewBooks":0,
               "totalRetrievedBooks":0,
               "createdAt":"2025-01-03T13:30:00Z"
            }
            """));

    task = RetrievalTask.builder()
        .id("task-id-1")
        .status(TaskStatus.REGISTERED)
        .params(HardcoverSearchParams.builder()
            .query("Two kings")
            .build())
        .totalNewBooks(0)
        .totalRetrievedBooks(0)
        .createdAt(OffsetDateTime.parse("2025-01-03T13:40:00Z"))
        .build();

    when(taskService.triggerTask(eq(BookSourcePlugin.HARDCOVER), any(HardcoverSearchParams.class)))
        .thenReturn(task);

    mockMvc.perform(post("/api/v1/books-retrieval/tasks/trigger-retrieval")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "source": "HARDCOVER",
                  "params":{
                     "query":"Two Kings",
                     "queryType":["AUTHOR", "TITLE"]
                  }
                }
                """)
            .with(ADMIN))
        .andExpect(status().isCreated())
        .andExpect(content().json("""
            {
               "id":"task-id-1",
               "status":"REGISTERED",
               "params":{
                  "source":"HARDCOVER",
                  "params":{
                     "query":"Two kings"
                  }
               },
               "totalNewBooks":0,
               "totalRetrievedBooks":0,
               "createdAt":"2025-01-03T13:40:00Z"
            }
            """));

  }

  @Test
  void triggerTask_BadRequest() throws Exception {

    mockMvc.perform(post("/api/v1/books-retrieval/tasks/trigger-retrieval")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "source": "GOOGLE",
                  "params": {
                     "isbn": "invalid-isbn-13",
                     "language":"invalid-language-code"
                  }
                }
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "fieldErrors":[
                   {
                      "field":"params.isbn",
                      "message":"Invalid ISBN-13 format."
                   },
                   {
                      "field":"params.language",
                      "message":"Invalid language code (ISO 639-2)."
                   }
                ]
             }
            """));

    when(taskService.triggerTask(eq(BookSourcePlugin.GOOGLE), any(GoogleBooksSearchParams.class)))
        .thenThrow(new UnsupportedRetrievalParamsException());

    mockMvc.perform(post("/api/v1/books-retrieval/tasks/trigger-retrieval")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "source": "GOOGLE",
                  "params": {}
                }
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error": "Unsupported params for the retrieval plugin"
             }
            """));

    mockMvc.perform(post("/api/v1/books-retrieval/tasks/trigger-retrieval")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "source": "UNKNOWN",
                  "params": {}
                }
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "fieldErrors": [
                  {
                    "field":"source",
                    "message":"Invalid enum value."
                  }
                ]
            }
            """));

  }

  @Test
  void searchByISBN_Ok() throws Exception {

    BookDraft draftGoogle = BookDraft.builder()
        .book(Book.builder()
            .isbn("9780765326355")
            .title("Elantris")
            .authors(List.of("Brandon Sanderson"))
            .published(LocalDate.parse("2005-08-31"))
            .genres(List.of(Genre.FANTASY))
            .tropes(List.of(Trope.HEROES_JOURNEY))
            .synopsis("A city of gods falls into darkness.")
            .imageLink("https://mock.image.com/elantris.jpg")
            .numPages(638)
            .build())
        .source(BookSourcePlugin.GOOGLE)
        .build();

    BookDraft draftHardcover = BookDraft.builder()
        .book(Book.builder()
            .isbn("9780765326355")
            .title("Elantris")
            .authors(List.of("Brandon Sanderson"))
            .published(LocalDate.parse("2005-08-31"))
            .build())
        .source(BookSourcePlugin.HARDCOVER)
        .build();

    when(retrievalService.byISBN("9780765326355"))
        .thenReturn(List.of(draftGoogle, draftHardcover));

    mockMvc.perform(get("/api/v1/books-retrieval/search/by-isbn/9780765326355")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            [
                 {
                    "book":{
                       "isbn":"9780765326355",
                       "title":"Elantris",
                       "genres":[
                          "FANTASY"
                       ],
                       "tropes":[
                          "HEROES_JOURNEY"
                       ],
                       "authors":[
                          "Brandon Sanderson"
                       ],
                       "published":"2005-08-31",
                       "synopsis":"A city of gods falls into darkness.",
                       "imageLink":"https://mock.image.com/elantris.jpg",
                       "numPages":638
                    },
                    "source":"GOOGLE"
                 },
                 {
                    "book":{
                       "isbn":"9780765326355",
                       "title":"Elantris",
                       "genres":[],
                       "tropes":[],
                       "authors":[
                          "Brandon Sanderson"
                       ],
                       "published":"2005-08-31",
                       "synopsis":"",
                       "numPages":0
                    },
                    "source":"HARDCOVER"
                 }
              ]
            """));

    // Empty list
    when(retrievalService.byISBN("9780765326355")).thenReturn(List.of());

    mockMvc.perform(get("/api/v1/books-retrieval/search/by-isbn/9780765326355")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            []
            """));

  }

  @Test
  void searchByISBN_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/search/by-isbn/invalid-isbn-13")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "fieldErrors":[
                   {
                      "field":"searchByISBN.isbn",
                      "message":"Invalid ISBN-13 format."
                   }
                ]
            }
            """));

  }


  @Test
  void searchByTitle_Ok() throws Exception {

    BookDraft draftGoogle = BookDraft.builder()
        .book(Book.builder()
            .isbn("9780765326355")
            .title("Elantris")
            .authors(List.of("Brandon Sanderson"))
            .published(LocalDate.parse("2005-08-31"))
            .genres(List.of(Genre.FANTASY))
            .tropes(List.of(Trope.HEROES_JOURNEY))
            .synopsis("A city of gods falls into darkness.")
            .imageLink("https://mock.image.com/elantris.jpg")
            .numPages(638)
            .build())
        .source(BookSourcePlugin.GOOGLE)
        .build();

    BookDraft draftHardcover = BookDraft.builder()
        .book(Book.builder()
            .isbn("9780765326355")
            .title("Elantris")
            .authors(List.of("Brandon Sanderson"))
            .published(LocalDate.parse("2005-08-31"))
            .build())
        .source(BookSourcePlugin.HARDCOVER)
        .build();

    when(retrievalService.byTitle("elantris"))
        .thenReturn(List.of(draftGoogle, draftHardcover));

    mockMvc.perform(get("/api/v1/books-retrieval/search/by-title/elantris")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            [
                 {
                    "book":{
                       "isbn":"9780765326355",
                       "title":"Elantris",
                       "genres":[
                          "FANTASY"
                       ],
                       "tropes":[
                          "HEROES_JOURNEY"
                       ],
                       "authors":[
                          "Brandon Sanderson"
                       ],
                       "published":"2005-08-31",
                       "synopsis":"A city of gods falls into darkness.",
                       "imageLink":"https://mock.image.com/elantris.jpg",
                       "numPages":638
                    },
                    "source":"GOOGLE"
                 },
                 {
                    "book":{
                       "isbn":"9780765326355",
                       "title":"Elantris",
                       "genres":[],
                       "tropes":[],
                       "authors":[
                          "Brandon Sanderson"
                       ],
                       "published":"2005-08-31",
                       "synopsis":"",
                       "numPages":0
                    },
                    "source":"HARDCOVER"
                 }
              ]
            """));

    // Empty list
    when(retrievalService.byTitle("elantris")).thenReturn(List.of());

    mockMvc.perform(get("/api/v1/books-retrieval/search/by-title/elantris")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            []
            """));
  }

  @Test
  void searchByTitle_BadRequest() throws Exception {
    mockMvc.perform(get("/api/v1/books-retrieval/search/by-title/ ")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"searchByTitle.title",
                     "message":"must not be blank"
                  }
               ]
            }
            """));
  }

  @Test
  void searchDrafts_Ok() throws Exception {

    PageResult<BookDraft> drafts = PageResult.<BookDraft>builder()
        .items(List.of(
            BookDraft.builder()
                .id("draft-id-1")
                .book(Book.builder()
                    .isbn("9780765326355")
                    .title("Elantris")
                    .authors(List.of("Brandon Sanderson"))
                    .published(LocalDate.parse("2005-08-31"))
                    .genres(List.of(Genre.FANTASY))
                    .tropes(List.of(Trope.HEROES_JOURNEY))
                    .synopsis("A city of gods falls into darkness.")
                    .imageLink("https://mock.image.com/elantris.jpg")
                    .numPages(638)
                    .build())
                .source(BookSourcePlugin.GOOGLE)
                .retrievalTask("task-id-1")
                .timestamp(OffsetDateTime.parse("2025-03-01T13:30:00Z"))
                .build(),
            BookDraft.builder()
                .id("draft-id-2")
                .book(Book.builder()
                    .isbn("9780765326355")
                    .title("Elantris")
                    .authors(List.of("Brandon Sanderson"))
                    .published(LocalDate.parse("2005-08-31"))
                    .build())
                .source(BookSourcePlugin.HARDCOVER)
                .retrievalTask("task-id-2")
                .timestamp(OffsetDateTime.parse("2025-03-02T13:30:00Z"))
                .build()
        ))
        .totalElements(2)
        .totalPages(1)
        .pageNumber(0)
        .pageSize(20)
        .build();

    when(retrievalService.searchDrafts(any(PageRequest.class))).thenReturn(drafts);

    mockMvc.perform(get("/api/v1/books-retrieval/drafts")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
                "items":[
                   {
                      "id":"draft-id-1",
                      "retrievalTask":"task-id-1",
                      "book":{
                         "isbn":"9780765326355",
                         "title":"Elantris",
                         "genres":[
                            "FANTASY"
                         ],
                         "tropes":[
                            "HEROES_JOURNEY"
                         ],
                         "authors":[
                            "Brandon Sanderson"
                         ],
                         "published":"2005-08-31",
                         "synopsis":"A city of gods falls into darkness.",
                         "imageLink":"https://mock.image.com/elantris.jpg",
                         "numPages":638
                      },
                      "timestamp":"2025-03-01T13:30:00Z",
                      "source":"GOOGLE"
                   },
                   {
                      "id":"draft-id-2",
                      "retrievalTask":"task-id-2",
                      "book":{
                         "isbn":"9780765326355",
                         "title":"Elantris",
                         "genres":[
            
                         ],
                         "tropes":[
            
                         ],
                         "authors":[
                            "Brandon Sanderson"
                         ],
                         "published":"2005-08-31",
                         "synopsis":"",
                         "numPages":0
                      },
                      "timestamp":"2025-03-02T13:30:00Z",
                      "source":"HARDCOVER"
                   }
                ],
                "pageNumber":0,
                "pageSize":20,
                "totalElements":2,
                "totalPages":1
            }
            """));

    // Empty list
    when(retrievalService.searchDrafts(any(PageRequest.class)))
        .thenReturn(PageResult.<BookDraft>builder()
            .items(List.of())
            .totalElements(0)
            .totalPages(0)
            .pageNumber(0)
            .pageSize(20)
            .build());

    mockMvc.perform(get("/api/v1/books-retrieval/drafts")
            .param("page", "0")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));

  }

  @Test
  void searchDrafts_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/books-retrieval/drafts")
            .param("page", "invalid")
            .param("size", "20")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'page': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
             }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/drafts")
            .param("page", "1")
            .param("size", "invalid")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'size': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/books-retrieval/drafts")
            .param("page", "-1")
            .param("size", "0")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"searchDrafts.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"searchDrafts.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }


  @Test
  void completeDrafts_Ok() throws Exception {

    when(retrievalService.completeDrafts(anyList()))
        .thenReturn(List.of("isbn-1", "isbn-2"));

    mockMvc.perform(put("/api/v1/books-retrieval/drafts/complete")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                ["draft-1", "draft-2"]
                """)
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            ["isbn-1","isbn-2"]
            """));

  }

  @Test
  void completeDrafts_BadRequest() throws Exception {

    mockMvc.perform(put("/api/v1/books-retrieval/drafts/complete")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                ["", "  "]
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
              "fieldErrors":[
                 {
                    "field":"completeDrafts.draftIds[0].<list element>",
                    "message":"must not be blank"
                 },
                 {
                    "field":"completeDrafts.draftIds[1].<list element>",
                    "message":"must not be blank"
                 }
              ]
            }
            """));

  }

  @Test
  void discardDrafts_Ok() throws Exception {

    when(retrievalService.discardDrafts(anyList()))
        .thenReturn(List.of("isbn-1", "isbn-2"));

    mockMvc.perform(put("/api/v1/books-retrieval/drafts/discard")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                ["draft-1", "draft-2"] 
                """)
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            ["isbn-1","isbn-2"]
            """));

  }

  @Test
  void discardDrafts_BadRequest() throws Exception {

    mockMvc.perform(put("/api/v1/books-retrieval/drafts/discard")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                ["", "  "] 
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
              "fieldErrors":[
                 {
                    "field":"discardDrafts.draftIds[0].<list element>",
                    "message":"must not be blank"
                 },
                 {
                    "field":"discardDrafts.draftIds[1].<list element>",
                    "message":"must not be blank"
                 }
              ]
            }
            """));

  }

}