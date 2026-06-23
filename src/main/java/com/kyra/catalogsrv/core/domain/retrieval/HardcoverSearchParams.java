package com.kyra.catalogsrv.core.domain.retrieval;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HardcoverSearchParams implements PluginSearchParams {

  private String query;

  private List<HardcoverBookQueryType> queryType;

}
