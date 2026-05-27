package com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GoogleVolumesResponseDto {

  private String kind;

  private List<GoogleVolumeDto> items;

  private int totalItems;

}
