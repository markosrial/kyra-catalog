package com.kyra.catalogsrv.presentation.rest.dtos.catalog;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageResultDto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CommonMapper.class})
public interface CatalogMapper {

  @Mapping(source = "bookId", target = "id")
  BookDto toBookDto(Book book);

  List<BookDto> toBookDtos(List<Book> books);

  PageResultDto<BookDto> toBookDtos(PageResult<Book> books);

  @Mapping(source = "book.bookId", target = "id")
  @Mapping(source = "book", target = ".")
  BookHitDto toBookHitDto(BookHit bookHit);

  PageResultDto<BookHitDto> toBookHitDtos(PageResult<BookHit> books);

  @Mapping(source = "id", target = "bookId")
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "modified", ignore = true)
  Book toBook(BookDto bookDto);

  List<Book> toBooks(List<BookDto> bookDtos);

  CatalogSearchFilter toCatalogSearchFilter(CatalogSearchDto catalogSearchDto);

}
