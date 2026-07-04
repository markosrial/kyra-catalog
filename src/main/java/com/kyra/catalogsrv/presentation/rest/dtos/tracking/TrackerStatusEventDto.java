package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrackerStatusEventDto {

  private String status;

  private LocalDate date;

  private Integer sequence;

}
