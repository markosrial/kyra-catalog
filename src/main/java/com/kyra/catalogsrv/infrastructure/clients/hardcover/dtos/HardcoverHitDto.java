package com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HardcoverHitDto {

  @JsonProperty("document")
  private HardcoverBookDto book;

}
