package com.kyra.catalogsrv.core.domain.tracking;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class TrackerStatusCommand {

  private TrackerStatus status;

  private LocalDate startDate;

  private LocalDate dropDate;

  private LocalDate finishDate;

}
