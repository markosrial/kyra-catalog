package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import com.kyra.catalogsrv.presentation.rest.dtos.catalog.BookDto;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookDraftDto {

  private String id;

  private String retrievalTask;

  private BookDto book;

  private OffsetDateTime timestamp;

  private String source;

}
