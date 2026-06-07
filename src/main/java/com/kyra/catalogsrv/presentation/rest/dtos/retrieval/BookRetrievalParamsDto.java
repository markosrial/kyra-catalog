package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.kyra.catalogsrv.common.validations.anotations.ValidEnum;
import com.kyra.catalogsrv.core.application.services.retrieval.BookSourceConstants;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookRetrievalParamsDto {

  @NotBlank
  @ValidEnum(enumClass = BookSourcePlugin.class)
  private String source;

  @JsonTypeInfo(
      use = JsonTypeInfo.Id.NAME,
      include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
      property = "source",
      defaultImpl = DefaultRetrievalParamsDto.class
  )
  @JsonSubTypes({
      @JsonSubTypes.Type(value = GoogleBooksRetrievalParamsDto.class, name = BookSourceConstants.GOOGLE_PLUGIN),
      @JsonSubTypes.Type(value = HardcoverRetrievalParamsDto.class, name = BookSourceConstants.HARDCOVER_PLUGIN)
  })
  @NotNull
  private @Valid SourceRetrievalParamsDto params;

}
