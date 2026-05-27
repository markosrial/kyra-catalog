package com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos;

import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.IndustryIdentifier.ISBN_13_TYPE;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VolumeInfo {

  private String title;

  private List<String> authors;

  private String publishedDate;

  private String description;

  private List<IndustryIdentifier> industryIdentifiers;

  private String mainCategory;

  private List<String> categories;

  private int pageCount;

  private ImageLinks imageLinks;

  private String language;

  public String getISBN13() {

    if (industryIdentifiers == null) {
      return null;
    }

    return this.industryIdentifiers.stream()
        .filter(identifier -> identifier.getType().equals(ISBN_13_TYPE))
        .findFirst()
        .map(ii -> ii.getIdentifier())
        .orElse(null);
  }

}
