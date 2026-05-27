package com.kyra.catalogsrv.core.domain.catalog;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogSearchFilter {

  @Builder.Default
  private String keywords = "";

  @Builder.Default
  private List<String> authors = new ArrayList<>();

  @Builder.Default
  private List<Genre> genres = new ArrayList<>();

  @Builder.Default
  private List<Trope> tropes = new ArrayList<>();

  private LocalDate fromDate;

  private LocalDate toDate;

}
