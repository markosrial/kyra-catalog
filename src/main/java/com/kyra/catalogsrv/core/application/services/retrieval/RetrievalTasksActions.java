package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.domain.common.IdGeneratorUtils;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.RetrievalTasksRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class RetrievalTasksActions {

    private final RetrievalTasksRepository tasksRepository;

    @Transactional
    public RetrievalTask createTask(PluginSearchParams searchParams) {

      RetrievalTask task = RetrievalTask.builder()
          .id(IdGeneratorUtils.randomUUIDString())
          .params(searchParams)
          .status(TaskStatus.REGISTERED)
          .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
          .build();

      return tasksRepository.save(task);

    }

    @Transactional
    public void startTask(String taskId) {

      if (tasksRepository.startTask(taskId) == 0) {
        throw new UnsupportedOperationException(String.format("Failed to start the task '%s'", taskId));
      }

    }

    @Transactional
    public boolean isCanceled(String taskId) {
      return tasksRepository.existsByIdAndStatus(taskId, TaskStatus.CANCELED);
    }

    @Transactional
    public void finishTask(String taskId, TaskStatus status, String error) {
      tasksRepository.finishTask(taskId, status, error);
    }

    @Transactional
    public int updateProgress(String taskId, int totalNew, int totalRetrieved) {
      return tasksRepository.updateTaskRecords(taskId, totalNew, totalRetrieved);
    }

}
