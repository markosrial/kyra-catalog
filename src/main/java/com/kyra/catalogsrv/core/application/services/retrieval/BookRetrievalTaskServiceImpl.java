package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.common.IdGeneratorUtils;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverBookQueryType;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTaskSort;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnsupportedRetrievalParamsException;
import com.kyra.catalogsrv.i18n.I18NEntityConstants;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.RetrievalTasksRepository;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class BookRetrievalTaskServiceImpl implements BookRetrievalTaskService {

  private final RetrievalTasksRepository retrievalTasksRepository;

  private final BookRetrievalPluginFactory pluginFactory;

  private final BookRetrievalRunnable bookRetrievalRunnable;

  private final Executor bookRetrievalExecutor;

  @Override
  public List<String> getPluginSources() {
    return Arrays.stream(BookSourcePlugin.values()).map(Enum::name).sorted().toList();
  }

  @Override
  public List<String> getHardcoverQueryTypes() {
    return Arrays.stream(HardcoverBookQueryType.values()).map(Enum::name).sorted().toList();
  }

  @Override
  @Transactional
  public RetrievalTask triggerTask(BookSourcePlugin sourcePlugin, PluginSearchParams searchParams)
      throws UnsupportedRetrievalParamsException {

    BookRetrievalPlugin plugin = pluginFactory.bySourcePlugin(sourcePlugin);

    // Throw error when the plugin type doesn't support the expected search params type
    if (!plugin.supportsSearchParams(searchParams)) {
      throw new UnsupportedRetrievalParamsException();
    }

    RetrievalTask task = RetrievalTask.builder()
        .id(IdGeneratorUtils.randomUUIDString())
        .params(searchParams)
        .status(TaskStatus.REGISTERED)
        .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
        .build();
    task = retrievalTasksRepository.save(task);
    // Make sure the task is persisted before running the task
    retrievalTasksRepository.flush();

    // Run the task asynchronously to retrieve books from the source plugin
    String taskId = task.getId();
    CompletableFuture.runAsync(
        () -> bookRetrievalRunnable.runTask(taskId, sourcePlugin, plugin, searchParams),
        bookRetrievalExecutor);

    // Return the generated task
    return task;

  }

  @Override
  @Transactional
  public RetrievalTask cancelTask(String taskId) throws InstanceNotFoundException {
    // Validate it exists
    this.getTask(taskId);

    // If the task doesn't change, then it can't be canceled
    if (retrievalTasksRepository.finishTask(taskId, TaskStatus.CANCELED, null) == 0) {
      throw new UnsupportedOperationException();
    }

    return this.getTask(taskId);
  }

  @Override
  @Transactional(readOnly = true)
  public RetrievalTask getTask(String taskId) throws InstanceNotFoundException {
    return retrievalTasksRepository.findById(taskId).orElseThrow(
        () -> new InstanceNotFoundException(I18NEntityConstants.RETRIEVAL_TASK, taskId));
  }

  @Override
  @Transactional(readOnly = true)
  public PageResult<RetrievalTask> getTasks(PageRequest pageOptions) {
    Page<RetrievalTask> result = retrievalTasksRepository.findAll(pageOptions.withSort(
        Sort.by(Sort.Direction.DESC, RetrievalTaskSort.CREATED_AT.getPropertyName())));
    return PageResult.fromPage(result);
  }

  @Override
  @Transactional(readOnly = true)
  public PageResult<RetrievalTask> getRecentCompletedTasks(Duration duration,
      PageRequest pageOptions) {
    Page<RetrievalTask> result = retrievalTasksRepository.findRetrievalTasksByStatusInAndCompletedAtAfter(
        TaskStatus.finishedStatus(), OffsetDateTime.now(ZoneOffset.UTC).minus(duration),
        pageOptions.withSort(
            Sort.by(Sort.Direction.DESC, RetrievalTaskSort.CREATED_AT.getPropertyName())));

    return PageResult.fromPage(result);
  }

  @Override
  @Transactional(readOnly = true)
  public PageResult<RetrievalTask> getActiveTasks(PageRequest pageOptions) {
    Page<RetrievalTask> result = retrievalTasksRepository.findRetrievalTasksByStatusIn(
        TaskStatus.pendingStatus(),
        // Set sort to get the most recent tasks first
        pageOptions.withSort(
            Sort.by(Sort.Direction.DESC, RetrievalTaskSort.CREATED_AT.getPropertyName())));
    return PageResult.fromPage(result);
  }

}
