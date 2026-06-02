package com.kyra.catalogsrv.presentation.rest;

import com.kyra.catalogsrv.common.validations.anotations.ValidISBN13;
import com.kyra.catalogsrv.configuration.security.UserPermissions;
import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalService;
import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalTaskService;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.RetrievalParamsException;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageResultDto;
import com.kyra.catalogsrv.presentation.rest.dtos.retrieval.BookDraftDto;
import com.kyra.catalogsrv.presentation.rest.dtos.retrieval.BookRetrievalMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.retrieval.BookRetrievalParamsDto;
import com.kyra.catalogsrv.presentation.rest.dtos.retrieval.RetrievalOptionsDto;
import com.kyra.catalogsrv.presentation.rest.dtos.retrieval.RetrievalTaskDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/books-retrieval")
@Validated
@AllArgsConstructor
public class BookRetrievalController {

  private BookRetrievalService bookRetrievalService;

  private BookRetrievalTaskService bookRetrievalTaskService;

  private BookRetrievalMapper bookRetrievalMapper;

  @GetMapping("/options")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("isAuthenticated()")
  public RetrievalOptionsDto getOptions() {
    return new RetrievalOptionsDto(
        bookRetrievalTaskService.getPluginSources(),
        bookRetrievalTaskService.getHardcoverQueryTypes());
  }

  /**
   * Tasks Management Operations
   **/

  @GetMapping("/tasks")
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_RETRIEVAL_TASKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public PageResultDto<RetrievalTaskDto> searchTasks(
      @PositiveOrZero @RequestParam(defaultValue = "0") int page,
      @Positive @RequestParam(defaultValue = "20") int size) {
    return bookRetrievalMapper.toRetrievalTaskDtos(
        bookRetrievalTaskService.getTasks(PageRequest.of(page, size)));
  }

  @GetMapping("/active-tasks")
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_RETRIEVAL_TASKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public PageResultDto<RetrievalTaskDto> searchActiveTasks(
      @PositiveOrZero @RequestParam(defaultValue = "0") int page,
      @Positive @RequestParam(defaultValue = "20") int size) {
    return bookRetrievalMapper.toRetrievalTaskDtos(
        bookRetrievalTaskService.getActiveTasks(PageRequest.of(page, size)));
  }

  @GetMapping("/recent-finished-tasks")
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_RETRIEVAL_TASKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public PageResultDto<RetrievalTaskDto> searchRecentFinishedTasks(
      @Positive @RequestParam(defaultValue = "3") int hoursBack,
      @PositiveOrZero @RequestParam(defaultValue = "0") int page,
      @Positive @RequestParam(defaultValue = "20") int size) {
    return bookRetrievalMapper.toRetrievalTaskDtos(
        bookRetrievalTaskService.getRecentCompletedTasks(Duration.of(hoursBack, ChronoUnit.HOURS),
            PageRequest.of(page, size)));
  }

  @GetMapping("/tasks/{taskId}")
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_RETRIEVAL_TASKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public RetrievalTaskDto getTaskDetails(@PathVariable String taskId)
      throws InstanceNotFoundException {
    return bookRetrievalMapper.toRetrievalTaskDto(bookRetrievalTaskService.getTask(taskId));
  }

  @PutMapping("/tasks/{taskId}/cancel")
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_RETRIEVAL_TASKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public RetrievalTaskDto cancelTask(@PathVariable String taskId) throws InstanceNotFoundException {
    return bookRetrievalMapper.toRetrievalTaskDto(bookRetrievalTaskService.cancelTask(taskId));
  }

  /**
   * Retrieval Operations
   **/

  @PostMapping("/tasks/trigger-retrieval")
  @PreAuthorize("hasAuthority('" + UserPermissions.EXECUTE_RETRIEVAL_TASKS + "')")
  @ResponseStatus(HttpStatus.CREATED)
  public RetrievalTaskDto triggerBookRetrievalTask(@Valid @RequestBody BookRetrievalParamsDto params)
      throws RetrievalParamsException {

    BookSourcePlugin source = BookSourcePlugin.fromValue(params.getSource());
    PluginSearchParams searchParams = bookRetrievalMapper.toExternalSearchParams(params);

    return bookRetrievalMapper.toRetrievalTaskDto(
        bookRetrievalTaskService.triggerTask(source, searchParams));
  }

  @GetMapping("/search/by-isbn/{isbn}")
  @PreAuthorize("hasAuthority('" + UserPermissions.QUERY_EXTERNAL_SOURCE_BOOKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public List<BookDraftDto> searchByISBN(@ValidISBN13 @PathVariable String isbn) {
    return bookRetrievalMapper.toBookDraftDtos(bookRetrievalService.byISBN(isbn));
  }

  @GetMapping("/search/by-title/{title}")
  @PreAuthorize("hasAuthority('" + UserPermissions.QUERY_EXTERNAL_SOURCE_BOOKS + "')")
  @ResponseStatus(HttpStatus.OK)
  public List<BookDraftDto> searchByTitle(@NotBlank @PathVariable String title) {
    return bookRetrievalMapper.toBookDraftDtos(bookRetrievalService.byTitle(title));
  }

  /**
   * Book drafts management operations
   **/

  @GetMapping("/drafts")
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_BOOK_DRAFTS + "')")
  @ResponseStatus(HttpStatus.OK)
  public PageResultDto<BookDraftDto> searchDrafts(
      @PositiveOrZero @RequestParam(defaultValue = "0") int page,
      @Positive @RequestParam(defaultValue = "20") int size) {
    return bookRetrievalMapper.toBookDraftDtos(
        bookRetrievalService.searchDrafts(PageRequest.of(page, size)));
  }

  @PutMapping("/drafts/complete")
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_BOOK_DRAFTS + "')")
  @ResponseStatus(HttpStatus.OK)
  public List<String> completeDrafts(@RequestBody List<@NotBlank String> draftIds)
      throws BatchLimitExceededException {
    return bookRetrievalService.completeDrafts(draftIds);
  }

  @PutMapping("/drafts/discard")
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_BOOK_DRAFTS + "')")
  @ResponseStatus(HttpStatus.OK)
  public List<String> discardDrafts(@RequestBody List<@NotBlank String> draftIds)
      throws BatchLimitExceededException {
    return bookRetrievalService.discardDrafts(draftIds);
  }

}
