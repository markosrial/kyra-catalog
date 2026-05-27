package com.kyra.catalogsrv.core.application.services.retrieval.plugins;

import com.kyra.catalogsrv.core.application.services.retrieval.BookSourceConstants;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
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
      // Partial date "yyyy-MM" -> Add middle of month value
      return LocalDate.parse(partialDate + "-15", fullFormatter);
    }

    if (partialDate.matches("\\d{4}")) {
      // Partial date "yyyy" -> Add middle of year value
      return LocalDate.parse(partialDate + "-06-01", fullFormatter);
    }

    // When no matching a date format set to null
    return null;
  }

  @Mapping(target = "book.isbn", source = "volumeInfo.ISBN13")
  @Mapping(target = "book.title", source = "volumeInfo.title")
  @Mapping(target = "book.authors", source = "volumeInfo.authors")
  @Mapping(target = "book.synopsis", source = "volumeInfo.description")
  @Mapping(target = "book.published", source = "volumeInfo.publishedDate", qualifiedByName = "parsePublishedDate")
  //@Mapping(target = "book.genres", expression = "java(mapGenres(dto.getGenres()))")
  @Mapping(target = "book.numPages", source = "volumeInfo.pageCount")
  @Mapping(target = "book.imageLink", source = "volumeInfo.imageLinks.thumbnail")
  @Mapping(target = "source", constant = BookSourceConstants.GOOGLE_PLUGIN)
  BookDraft fromGoogleBook(GoogleVolumeDto googleVolume);

  List<BookDraft> fromGoogleBooks(List<GoogleVolumeDto> googleVolumes);

  @Mapping(target = "book.title", source = "title")
  @Mapping(target = "book.synopsis", source = "description")
  @Mapping(target = "book.isbn", source = "ISBN13")
  @Mapping(target = "book.authors", source = "authorNames")
  @Mapping(target = "book.published", source = "releaseDate", qualifiedByName = "parsePublishedDate")
  //@Mapping(target = "book.genres", expression = "java(mapGenres(dto.getGenres()))")
  @Mapping(target = "book.numPages", source = "pages")
  @Mapping(target = "book.imageLink", source = "image.url")
  @Mapping(target = "source", constant = BookSourceConstants.HARDCOVER_PLUGIN)
  BookDraft fromHardcoverBook(HardcoverBookDto hardcoverBook);

  List<BookDraft> fromHardcoverBooks(List<HardcoverBookDto> hardcoverBooks);

}
