package com.kyra.catalogsrv.presentation.rest;

import com.kyra.catalogsrv.configuration.security.UserPermissions;
import com.kyra.catalogsrv.core.application.services.catalog.CatalogService;
import com.kyra.catalogsrv.core.domain.catalog.BookSort;
import com.kyra.catalogsrv.core.domain.common.PageOptions;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceException;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.BookDto;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.BookHitDto;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.CatalogMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.CatalogOptionsDto;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.CatalogSearchDto;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageResultDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalog")
@AllArgsConstructor
@Validated
public class CatalogController {

  CatalogService catalogService;

  CatalogMapper catalogMapper;

  CommonMapper commonMapper;

  /**
   * Main Operations
   **/

  @GetMapping("/options")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("isAuthenticated()")
  public CatalogOptionsDto getOptions() {
    return new CatalogOptionsDto(
        catalogService.getAllGenres(),
        catalogService.getAllTropes());
  }

  @PostMapping("/books")
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_CATALOG + "')")
  public BookDto addBook(@Valid @RequestBody BookDto bookDto) throws InstanceException {
    return catalogMapper.toBookDto(catalogService.addBook(catalogMapper.toBook(bookDto)));
  }

  @PostMapping("/books/batch")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_CATALOG + "')")
  public List<BookDto> addBooks(@RequestBody List<@Valid BookDto> bookDtos)
      throws BatchLimitExceededException {
    return catalogMapper.toBookDtos(catalogService.addBooks(catalogMapper.toBooks(bookDtos)));
  }

  @PutMapping("/books/{bookId}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_CATALOG + "')")
  public BookDto updateBook(@PathVariable String bookId, @Valid @RequestBody BookDto bookDto)
      throws InstanceException {

    bookDto.setId(bookId);

    return catalogMapper.toBookDto(catalogService.updateBook(catalogMapper.toBook(bookDto)));

  }

  @GetMapping("/books/{bookId}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_CATALOG + "')")
  public BookDto getBookDetails(@PathVariable String bookId) throws InstanceException {
    return catalogMapper.toBookDto(catalogService.getBook(bookId));
  }

  @GetMapping("/books/isbn/{isbn}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_CATALOG + "')")
  public BookDto getBookDetailsByIsbn(@PathVariable String isbn) throws InstanceException {
    return catalogMapper.toBookDto(catalogService.getBookByISBN(isbn));
  }


  @GetMapping("/books/last-published")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_CATALOG + "')")
  public PageResultDto<BookDto> lastPublishedBooks(
      @PositiveOrZero @RequestParam(defaultValue = "0") int page,
      @Positive @RequestParam(defaultValue = "20") int size) {
    return catalogMapper.toBookDtos(
        catalogService.getLastPublishedBooks(PageRequest.of(page, size)));
  }

  @PostMapping("/books/search")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_CATALOG + "')")
  public PageResultDto<BookHitDto> searchBooks(
      @Valid @RequestBody CatalogSearchDto catalogSearchDto) {
    return catalogMapper.toBookHitDtos(
        catalogService.searchBooks(
            catalogMapper.toCatalogSearchFilter(catalogSearchDto),
            commonMapper.toPageRequest(catalogSearchDto.getPageRequest())));
  }

  /**
   * Extended retrieval operations
   **/

  @GetMapping("/books/author/{author}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_CATALOG + "')")
  public PageResultDto<BookDto> getAuthorBooks(@PathVariable String author,
      @PositiveOrZero @RequestParam(defaultValue = "0") int page,
      @Positive @RequestParam(defaultValue = "20") int size) {
    return catalogMapper.toBookDtos(catalogService.getAuthorBooks(author,
        PageOptions.<BookSort>builder().page(page).size(size).sortProperty(BookSort.PUBLISH_DATE)
            .sortDirection(Sort.Direction.DESC).build()));
  }

  @GetMapping("/authors/autocomplete")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.READ_CATALOG + "')")
  public List<String> getAuthorNames(@RequestParam String prefixName,
      @Positive @RequestParam(defaultValue = "10") int size) {
    return catalogService.autocompleteAuthors(prefixName, size);
  }

}
