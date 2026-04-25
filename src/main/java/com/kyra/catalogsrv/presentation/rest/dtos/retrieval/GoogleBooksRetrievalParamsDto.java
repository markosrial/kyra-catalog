package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import com.kyra.catalogsrv.common.validations.anotations.ValidISBN13;
import com.kyra.catalogsrv.common.validations.anotations.ValidISOLocale;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GoogleBooksRetrievalParamsDto extends SourceRetrievalParamsDto {

  private String title;

  private String author;

  private List<String> subjects;

  @ValidISBN13
  private String isbn;

  @ValidISOLocale
  private String language;

}
