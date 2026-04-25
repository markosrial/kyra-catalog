package com.kyra.catalogsrv.core.domain.retrieval;

import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIConstants;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HardcoverBookQueryType {

  AUTHOR(List.of(HardcoverAPIConstants.BOOK_AUTHOR_NAMES)),
  DEFAULT(List.of(
      HardcoverAPIConstants.BOOK_TITLE,
      HardcoverAPIConstants.BOOK_ALTERNATIVE_TITLES,
      HardcoverAPIConstants.BOOK_SERIES_NAMES,
      HardcoverAPIConstants.BOOK_AUTHOR_NAMES,
      HardcoverAPIConstants.BOOK_GENRES)),
  GENRES(List.of(HardcoverAPIConstants.BOOK_GENRES)),
  TITLE(List.of(
      HardcoverAPIConstants.BOOK_ALTERNATIVE_TITLES,
      HardcoverAPIConstants.BOOK_SERIES_NAMES,
      HardcoverAPIConstants.BOOK_TITLE));

  private List<String> relatedFields;

}
