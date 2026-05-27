package com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GoogleVolumeDto {

  private String selfLink;

  private VolumeInfo volumeInfo;

}
