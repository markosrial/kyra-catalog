package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import java.time.LocalDate;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrackerStatsDto {

  private Map<String, Long> statuses;

  private Map<String, Long> authors;

  private Map<String, Long> genres;

  private Map<String, Long> tropes;

  private LocalDate fromDate;

}
