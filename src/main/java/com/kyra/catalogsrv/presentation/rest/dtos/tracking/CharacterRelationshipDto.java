package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CharacterRelationshipDto {

  @NotBlank
  @Size(min = 1, max = 50)
  private String characterA;

  @NotBlank
  @Size(min = 1, max = 50)
  private String characterB;

}
