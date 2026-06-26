package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import com.kyra.catalogsrv.common.validations.anotations.ValidEnum;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MyTrackersSearchDto {

  @NotNull
  @ValidEnum(enumClass = TrackerStatus.class)
  private String status;

  private @Valid PageRequestDto pageRequest = new PageRequestDto();

}