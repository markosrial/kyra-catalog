package com.kyra.catalogsrv.core.application.services.retrieval.plugins.hardcover;

import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalConfigProperties;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookDraftMapper;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIClient;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIConstants;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class HardcoverRetrievalPlugin implements BookRetrievalPlugin<HardcoverSearchParams> {

  private HardcoverAPIClient hardcoverAPIClient;

  private BookDraftMapper bookDraftMapper;

  private BookRetrievalConfigProperties config;

  @Override
  public BookSourcePlugin getSource() {
    return BookSourcePlugin.HARDCOVER;
  }

  @Override
  public int maxPageSize() {
    return config.getHardcoverPageSize();
  }

  @Override
  public boolean supportsSearchParams(PluginSearchParams searchParams) {
    return searchParams instanceof HardcoverSearchParams;
  }

  @Override
  public List<BookDraft> findBooks(HardcoverSearchParams params, int page) {

    List<HardcoverBookDto> hardcoverBooks = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .query(params.getQuery())
            .fields(getSearchRelatedFields(params))
            .page(page)
            .perPage(maxPageSize())
            .build());

    return bookDraftMapper.fromHardcoverBooks(hardcoverBooks);
  }

  @Override
  public Optional<BookDraft> getBookByISBN(String isbn) {

    if (isbn == null || isbn.isBlank()) {
      return Optional.empty();
    }

    List<HardcoverBookDto> hardcoverBooks = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .query(isbn)
            .fields(List.of(HardcoverAPIConstants.BOOK_ISBNS))
            .page(0)
            .perPage(1)
            .build());

    if (hardcoverBooks.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(bookDraftMapper.fromHardcoverBook(hardcoverBooks.get(0)));
  }

  @Override
  public Optional<BookDraft> getBookByTitle(String title) {

    if (title == null || title.isBlank()) {
      return Optional.empty();
    }
    
    List<HardcoverBookDto> hardcoverBooks = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .query(title)
            .fields(List.of(HardcoverAPIConstants.BOOK_TITLE))
            .page(0)
            .perPage(1)
            .build());

    if (hardcoverBooks.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(bookDraftMapper.fromHardcoverBook(hardcoverBooks.get(0)));
  }

  private List<String> getSearchRelatedFields(HardcoverSearchParams searchParams) {

    if (searchParams.getQueryType() == null) {
      return List.of();
    }

    return searchParams.getQueryType().stream()
        .flatMap(t -> t.getRelatedFields().stream())
        // Ignore duplicates
        .collect(Collectors.toSet())
        .stream().toList();

  }

}
