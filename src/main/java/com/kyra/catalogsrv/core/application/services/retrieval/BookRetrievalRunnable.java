package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.BookDraftsRepository;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.CatalogRepository;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.RetrievalTasksRepository;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.naming.LimitExceededException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class BookRetrievalRunnable {

  private CatalogRepository catalogRepository;

  private BookDraftsRepository bookDraftsRepository;

  private RetrievalTasksRepository retrievalTasksRepository;

  private BookRetrievalConfigProperties config;

  @Transactional
  public void runTask(String taskId, BookSourcePlugin sourcePlugin, BookRetrievalPlugin plugin,
      PluginSearchParams searchParams) {

    try {

      final int MAX_ERROR_COUNT = config.getMaxSingleTaskErrors();
      final int MAX_BATCH_SIZE = config.getMaxSingleTaskBatchSize();

      if (retrievalTasksRepository.startTask(taskId) == 0) {
        throw new UnsupportedOperationException(String.format("Failed to start the task '%s'", taskId));
      }

      // Retrieving iteration
      int page = 0;
      int count = 0;
      int totalSaved = 0;
      int totalRetrieved = 0;
      int retrievalErrorCount = 0;
      boolean hasMore = true;

      while (hasMore && count < MAX_BATCH_SIZE) {

        // User marks the task as canceled in the middle of the execution,
        // so the process stops and skip the remaining iterations
        if (retrievalTasksRepository.existsByIdAndStatus(taskId, TaskStatus.CANCELED)) {
          retrievalTasksRepository.finishTask(taskId, TaskStatus.CANCELED, null);
          return;
        }

        List<BookDraft> drafts;

        // Iteration to find next page books from source
        try {

          drafts = plugin.findBooks(searchParams, page);
          Objects.requireNonNull(drafts);
          // Clean books without ISBN-13
          drafts = drafts.stream().filter(d -> d.getBook().getIsbn() != null).toList();

        } catch (Exception e) {

          log.error("Retrieval error with source plugin {}", sourcePlugin.name(), e);
          retrievalErrorCount++;

          if (retrievalErrorCount > MAX_ERROR_COUNT) {
            throw new LimitExceededException(
                String.format("Exceeded the retrieval error limit with %d attempts",
                    retrievalErrorCount));
          }

          continue;
        }

        count += drafts.size();
        // No next results -> stop process
        if (drafts.isEmpty()) {
          hasMore = false;
        }

        if (count > MAX_BATCH_SIZE) {
          int toRemove = count - MAX_BATCH_SIZE;
          // Remove last N elements
          drafts = drafts.stream().limit((long) drafts.size() - toRemove).toList();

        }
        // Add new draft size to total retrieved
        totalRetrieved += drafts.size();

        // 1. Check if books are new and filter existent ones
        List<String> draftISBNs = drafts.stream().map(d -> d.getBook().getIsbn()).toList();
        Set<String> existentISBNs = catalogRepository.existentIsbns(draftISBNs);

        if (!existentISBNs.isEmpty()) {
          drafts = drafts.stream().filter(d -> !existentISBNs.contains(d.getBook().getIsbn()))
              .toList();
        }

        // 2. Save drafts to review
        if (!drafts.isEmpty()) {
          drafts.forEach(d -> d.setRetrievalTask(taskId));
          bookDraftsRepository.saveAll(drafts);
          totalSaved += drafts.size();
        }

        // 3. Update task progress
        retrievalTasksRepository.updateTaskRecords(taskId, totalSaved, totalRetrieved);
        page++;
      }

      retrievalTasksRepository.finishTask(taskId, TaskStatus.COMPLETED, null);

    } catch (Exception e) {
      retrievalTasksRepository.finishTask(taskId, TaskStatus.FAILED,
          ExceptionUtils.getStackTrace(e));
    }
  }

}
