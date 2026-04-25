package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HardcoverRetrievalParamsDto extends SourceRetrievalParamsDto {

  private String query;

  private List<String> queryType;

}
