package com.kyra.catalogsrv.infrastructure.repositories.jpa;

import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RetrievalTasksRepository extends JpaRepository<RetrievalTask, String> {

  Page<RetrievalTask> findRetrievalTasksByStatusIn(List<TaskStatus> statuses, Pageable pageable);

  Page<RetrievalTask> findRetrievalTasksByStatusInAndCompletedAtAfter(List<TaskStatus> statuses,
      OffsetDateTime since, Pageable pageable);

  boolean existsByIdAndStatus(String id, TaskStatus status);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("""
      update RetrievalTask t
      set t.status = TaskStatus.IN_PROGRESS
      where t.id = :id
          and t.status = TaskStatus.REGISTERED
      """)
  int startTask(String id);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("""
      update RetrievalTask t
      set t.status = :status, t.completedAt = CURRENT_TIMESTAMP, t.errorMessage = :errorMessage
      where t.id = :id
          and t.status in (TaskStatus.REGISTERED, TaskStatus.IN_PROGRESS)
      """)
  int finishTask(String id, TaskStatus status, String errorMessage);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("""
      update RetrievalTask t
      set t.totalNewBooks = :totalNew, t.totalRetrievedBooks = :totalRetrieved
      where t.id = :id
      """)
  int updateTaskRecords(String id, int totalNew, int totalRetrieved);

}
