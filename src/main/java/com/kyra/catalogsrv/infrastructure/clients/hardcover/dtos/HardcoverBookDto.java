package com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kyra.catalogsrv.common.utils.BookUtils;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HardcoverBookDto {

  private String title;

  private String description;

  private List<String> isbns;

  private List<String> genres;

  @JsonProperty("author_names")
  private List<String> authorNames;

  @JsonProperty("release_date")
  private String releaseDate;

  @JsonProperty("release_year")
  private String releaseYear;

  private Integer pages;

  private HardcoverImage image;

  public String getISBN13() {

    if (isbns == null) {
      return null;
    }

    return isbns.stream()
        .filter(isbn -> isbn != null && BookUtils.ISBN13_PATTERN.matcher(isbn).matches())
        .map(BookUtils::normalizeISBN)
        .findFirst()
        .orElse(null);
  }

}
