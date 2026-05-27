package com.kyra.catalogsrv.core.domain.retrieval;

import com.kyra.catalogsrv.core.domain.catalog.Genre;
import java.util.List;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class GoogleBooksSearchParams implements PluginSearchParams {

  private String title;

  private String author;

  @Builder.Default
  private List<Genre> subjects = List.of();

  private String isbn;

  private Locale language;

}
