package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnprocessableRetrievalParamsException;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.CatalogMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageResultDto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CatalogMapper.class, CommonMapper.class})
public interface BookRetrievalMapper {

  RetrievalTaskDto toRetrievalTaskDto(RetrievalTask retrievalTask);

  PageResultDto<RetrievalTaskDto> toRetrievalTaskDtos(PageResult<RetrievalTask> retrievalTask);

  GoogleBooksRetrievalParamsDto toGoogleBooksSearchParamsDto(GoogleBooksSearchParams google);

  HardcoverRetrievalParamsDto toHardcoverSearchParamsDto(HardcoverSearchParams hardcover);

  BookDraftDto toBookDraftDto(BookDraft bookDraft);

  List<BookDraftDto> toBookDraftDtos(List<BookDraft> bookDraft);

  PageResultDto<BookDraftDto> toBookDraftDtos(PageResult<BookDraft> bookDraft);

  @Mapping(target = "isbn", source = "isbn", qualifiedByName = "normalizeISBN")
  @Mapping(target = "language", source = "language", qualifiedByName = "iso2ToLocale")
  GoogleBooksSearchParams toGoogleBooksSearchParams(GoogleBooksRetrievalParamsDto google);

  HardcoverSearchParams toHardcoverSearchParams(HardcoverRetrievalParamsDto hardcover);

  default PluginSearchParams toExternalSearchParams(BookRetrievalParamsDto params)
      throws UnprocessableRetrievalParamsException {

    return switch (params.getParams()) {
      case GoogleBooksRetrievalParamsDto googleParamsDto ->
          toGoogleBooksSearchParams(googleParamsDto);
      case HardcoverRetrievalParamsDto hardcoverParamsDto ->
          toHardcoverSearchParams(hardcoverParamsDto);
      default -> throw new UnprocessableRetrievalParamsException(params.getSource());
    };

  }

  default BookRetrievalParamsDto toBookRetrievalParamsDto(PluginSearchParams params)
      throws UnprocessableRetrievalParamsException {

    return switch (params) {
      case GoogleBooksSearchParams googleParams -> BookRetrievalParamsDto.builder()
          .source(BookSourcePlugin.GOOGLE.name())
          .params(toGoogleBooksSearchParamsDto(googleParams))
          .build();
      case HardcoverSearchParams hardcoverParams -> BookRetrievalParamsDto.builder()
          .source(BookSourcePlugin.HARDCOVER.name())
          .params(toHardcoverSearchParamsDto(hardcoverParams))
          .build();
      default -> throw new UnprocessableRetrievalParamsException(params.getClass().getName());
    };

  }

}