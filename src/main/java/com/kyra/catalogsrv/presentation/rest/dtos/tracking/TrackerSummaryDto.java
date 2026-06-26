package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrackerSummaryDto {

  private Integer id;

  private String bookId;

  private String bookTitle;

  private String format;

  private String status;

  private Integer rating;

  private LocalDate startDate;

  private LocalDate finishDate;

  private LocalDate dropDate;

}
