package com.kyra.catalogsrv.presentation.rest.dtos.catalog;

import com.kyra.catalogsrv.common.validations.anotations.ValidEnum;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatalogSearchDto {

  private String keywords;

  private List<@NotBlank String> authors;

  private List<@ValidEnum(enumClass = Genre.class) String> genres;

  private List<@ValidEnum(enumClass = Trope.class) String> tropes;

  private LocalDate fromDate;

  private LocalDate toDate;

  private @Valid PageRequestDto pageRequest = new PageRequestDto();

}
