package com.kyra.catalogsrv.core.domain.tracking;

import java.time.LocalDate;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class TrackerStats {

  private Map<String, Long> statuses;

  private Map<String, Long> authors;

  private Map<String, Long> genres;

  private Map<String, Long> tropes;

  private LocalDate fromDate;

}
