package com.kyra.catalogsrv.core.domain.tracking.exceptions;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InvalidTrackerDatesException extends TrackerStatusException {

  private String firstDateKey;

  private LocalDate firstDate;

  private String lastDateKey;

  private LocalDate lastDate;

}
