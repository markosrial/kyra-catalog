package com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HardcoverResultsDto {

  private Integer found;

  @JsonProperty("out_of")
  private Integer outOf;

  private List<HardcoverHitDto> hits;

}
