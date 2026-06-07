package com.kyra.catalogsrv.core.application.services.retrieval.plugins;

import com.kyra.catalogsrv.core.application.services.retrieval.BookSourceConstants;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
    componentModel = "spring",
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface BookDraftMapper {

  @Named("parsePublishedDate")
  static LocalDate parsePublishedDate(String partialDate) {

    if (partialDate == null) {
      return null;
    }

    DateTimeFormatter fullFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    if (partialDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
      return LocalDate.parse(partialDate, fullFormatter);
    }

    if (partialDate.matches("\\d{4}-\\d{2}")) {
      // Partial date "yyyy-MM" -> Add value middle of month
      return LocalDate.parse(partialDate + "-15", fullFormatter);
    }

    if (partialDate.matches("\\d{4}")) {
      // Partial date "yyyy" -> Add value middle of year
      return LocalDate.parse(partialDate + "-06-01", fullFormatter);
    }

    // When no matching a date format set to null
    return null;
  }

  @BeanMapping(
      ignoreByDefault = true,
      nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
  )
  @Mapping(target = "isbn", source = "volumeInfo.ISBN13")
  @Mapping(target = "title", source = "volumeInfo.title")
  @Mapping(target = "authors", source = "volumeInfo.authors")
  @Mapping(target = "published", source = "volumeInfo.publishedDate", qualifiedByName = "parsePublishedDate")
  @Mapping(target = "numPages", source = "volumeInfo.pageCount")
  //@Mapping(target = "genres", expression = "java(mapGenres(dto.getGenres()))")
  @Mapping(target = "synopsis", source = "volumeInfo.description")
  @Mapping(target = "imageLink", source = "volumeInfo.imageLinks.thumbnail")
  Book fromGoogleVolume(GoogleVolumeDto googleVolume);

  @Mapping(target = "book", source = ".")
  @Mapping(target = "source", constant = BookSourceConstants.GOOGLE_PLUGIN)
  BookDraft fromGoogleBook(GoogleVolumeDto googleVolume);

  List<BookDraft> fromGoogleBooks(List<GoogleVolumeDto> googleVolumes);

  @BeanMapping(
      ignoreByDefault = true,
      nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
  )
  @Mapping(target = "title", source = "title")
  @Mapping(target = "isbn", source = "ISBN13")
  @Mapping(target = "authors", source = "authorNames")
  @Mapping(target = "published", source = "releaseDate", qualifiedByName = "parsePublishedDate")
  //@Mapping(target = "genres", expression = "java(mapGenres(dto.getGenres()))")
  @Mapping(target = "numPages", source = "pages")
  @Mapping(target = "synopsis", source = "description")
  @Mapping(target = "imageLink", source = "image.url")
  Book fromHardcoverBookDto(HardcoverBookDto hardcoverBook);

  @Mapping(target = "book", source = ".")
  @Mapping(target = "source", constant = BookSourceConstants.HARDCOVER_PLUGIN)
  BookDraft fromHardcoverBook(HardcoverBookDto hardcoverBook);

  List<BookDraft> fromHardcoverBooks(List<HardcoverBookDto> hardcoverBooks);

}
