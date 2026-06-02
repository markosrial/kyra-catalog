package com.kyra.catalogsrv.infrastructure.clients.googlebooks;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class GoogleBookSearch {

  @Builder.Default
  private String title = "";

  @Builder.Default
  private String author = "";

  @Builder.Default
  private List<String> subjects = List.of();

  @Builder.Default
  private String isbn = "";

  @Builder.Default
  private String language = "";

  private int startIndex;

  @Builder.Default
  private int maxResults = 20;

  public boolean isFiltering() {
    return !title.isBlank() || !author.isBlank() || !subjects.isEmpty() || !isbn.isBlank();
  }

}
