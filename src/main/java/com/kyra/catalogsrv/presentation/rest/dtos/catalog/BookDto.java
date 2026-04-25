package com.kyra.catalogsrv.presentation.rest.dtos.catalog;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.kyra.catalogsrv.common.validations.anotations.ValidEnum;
import com.kyra.catalogsrv.common.validations.anotations.ValidISBN13;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookDto {

  private String id;

  @NotBlank
  @ValidISBN13
  private String isbn;

  @NotBlank
  private String title;

  @Size(min = 1, max = 20)
  @NotNull
  private Set<@ValidEnum(enumClass = Genre.class) String> genres;

  @Size(max = 20)
  @NotNull
  private Set<@ValidEnum(enumClass = Trope.class) String> tropes;

  @Size(min = 1, max = 10)
  @NotNull
  private Set<String> authors;

  @NotNull
  @JsonSerialize(using = LocalDateSerializer.class)
  private LocalDate published;

  @NotNull
  private String synopsis;

  private String imageLink;

  @PositiveOrZero
  private int numPages;

}
