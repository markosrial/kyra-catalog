package com.kyra.catalogsrv.infrastructure.clients.hardcover;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class HardcoverBookSearch {

  private String query;

  private List<String> fields;

  private int page;

  @Builder.Default
  private int perPage = 20;

}
