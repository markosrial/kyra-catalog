package com.kyra.catalogsrv.presentation.rest.dtos.catalog;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookHitDto extends BookDto {

  private BookHighlightsDto highlights;

}
