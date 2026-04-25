package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RetrievalTaskDto {

  private String id;

  private String status;

  private BookRetrievalParamsDto params;

  private long totalNewBooks;

  private long totalRetrievedBooks;

  private OffsetDateTime createdAt;

  private OffsetDateTime completedAt;

}
