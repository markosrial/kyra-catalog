package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Range;

@Getter
@Setter
public class CriteriaRatingsDto {

  @Range(min = 1, max = 5)
  private Integer love;

  @Range(min = 1, max = 5)
  private Integer plot;

  @Range(min = 1, max = 5)
  private Integer ending;

}
