package com.kyra.catalogsrv.core.domain.catalog;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;


@Getter
@Builder
@AllArgsConstructor
public class BookSearchFacets {

  @Builder.Default
  private final Map<String, Long> authors = Map.of();

  @Builder.Default
  private final Map<String, Long> genres = Map.of();

  @Builder.Default
  private final Map<String, Long> tropes = Map.of();

}
