package com.kyra.catalogsrv.core.domain.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.IndexNames;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = IndexNames.CATALOG, createIndex = false)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Book {

  @Id
  private String bookId;

  @Field(type = FieldType.Keyword)
  private String isbn;

  private String title;

  @Builder.Default
  private List<Genre> genres = new ArrayList<>();

  @Builder.Default
  private List<Trope> tropes = new ArrayList<>();

  @Builder.Default
  private List<String> authors = new ArrayList<>();

  @Field(type = FieldType.Date, format = DateFormat.date)
  private LocalDate published;

  private int numPages;

  @Builder.Default
  private String synopsis = "";

  private String imageLink;

  @Field(type = FieldType.Date, format = DateFormat.date_time)
  @CreatedDate
  private OffsetDateTime created;

  @Field(type = FieldType.Date, format = DateFormat.date_time)
  @LastModifiedDate
  private OffsetDateTime modified;

}
