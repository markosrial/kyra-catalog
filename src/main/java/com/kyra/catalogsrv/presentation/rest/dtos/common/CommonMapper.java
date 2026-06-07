package com.kyra.catalogsrv.presentation.rest.dtos.common;

import com.kyra.catalogsrv.common.utils.BookUtils;
import java.util.Locale;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.data.domain.PageRequest;

@Mapper(componentModel = "spring")
public interface CommonMapper {

  @Named("normalizeISBN")
  static String normalizeISBN(final String rawISBN) {
    return BookUtils.normalizeISBN(rawISBN);
  }

  @Named("iso2ToLocale")
  static Locale iso2ToLocale(String language) {

    if (language == null) {
      return null;
    }

    return Locale.forLanguageTag(language);
  }

  default PageRequest toPageRequest(PageRequestDto pageRequestDto) {
    return PageRequest.of(pageRequestDto.getPage(), pageRequestDto.getSize());
  }

}
