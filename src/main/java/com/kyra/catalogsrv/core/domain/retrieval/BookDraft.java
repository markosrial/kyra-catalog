package com.kyra.catalogsrv.core.domain.retrieval;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.IndexNames;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(indexName = IndexNames.BOOK_DRAFTS, createIndex = false)
public class BookDraft {

  @Id
  private String id;

  private String retrievalTask;

  private Book book;

  @Field(type = FieldType.Date, format = DateFormat.date_time)
  @CreatedDate
  private OffsetDateTime timestamp;

  private BookSourcePlugin source;

}
