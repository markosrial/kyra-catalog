package com.kyra.catalogsrv.core.domain.retrieval;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "retrieval_tasks")
public class RetrievalTask {

  @Id
  private String id;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 50)
  private TaskStatus status;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "params", nullable = false, columnDefinition = "jsonb")
  private PluginSearchParams params;

  @Builder.Default
  @Column(name = "total_new_books", nullable = false)
  private int totalNewBooks = 0;

  @Builder.Default
  @Column(name = "total_retrieved_books", nullable = false)
  private int totalRetrievedBooks = 0;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "completed_at")
  private OffsetDateTime completedAt;

  @Column(name = "error_message", columnDefinition = "text")
  private String errorMessage;

}
