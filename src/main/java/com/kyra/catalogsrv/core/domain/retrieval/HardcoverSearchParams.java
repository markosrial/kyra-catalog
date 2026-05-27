package com.kyra.catalogsrv.core.domain.retrieval;

import java.util.List;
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
public class HardcoverSearchParams implements PluginSearchParams {

  private String query;

  private List<HardcoverBookQueryType> queryType;

}
