package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.application.services.catalog.CatalogService;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraftSort;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.BookDraftsRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class BookRetrievalServiceImpl implements BookRetrievalService {

  private BookDraftsRepository bookDraftsRepository;

  private CatalogService catalogService;

  private BookRetrievalConfigProperties bookRetrievalProperties;

  private BookRetrievalPluginFactory pluginFactory;

  @Override
  public List<BookDraft> byISBN(String isbn) {

    CompletableFuture<Optional<BookDraft>> googleFuture = CompletableFuture.<Optional<BookDraft>>supplyAsync(
            () -> pluginFactory.bySourcePlugin(BookSourcePlugin.GOOGLE).getBookByISBN(isbn))
        .exceptionally(ex -> {
          log.error("Error fetching from GOOGLE plugin", ex);
          return Optional.<BookDraft>empty();
        });

    CompletableFuture<Optional<BookDraft>> hardcoverFuture = CompletableFuture.<Optional<BookDraft>>supplyAsync(
            () -> pluginFactory.bySourcePlugin(BookSourcePlugin.HARDCOVER).getBookByISBN(isbn))
        .exceptionally(ex -> {
          log.error("Error fetching from HARDCOVER plugin", ex);
          return Optional.empty();
        });

    // Wait to all for completion
    CompletableFuture.allOf(googleFuture, hardcoverFuture).join();

    //  Get results
    Optional<BookDraft> googleBookResult = googleFuture.join();
    Optional<BookDraft> hardcoverBookResult = hardcoverFuture.join();

    List<BookDraft> bookDrafts = new ArrayList<>();
    googleBookResult.ifPresent(bookDrafts::add);
    hardcoverBookResult.ifPresent(bookDrafts::add);

    return bookDrafts;
  }

  @Override
  public List<BookDraft> byTitle(String title) {

    CompletableFuture<Optional> googleFuture = CompletableFuture.supplyAsync(
            () -> pluginFactory.bySourcePlugin(BookSourcePlugin.GOOGLE).getBookByTitle(title))
        .exceptionally(ex -> {
          log.error("Error fetching from GOOGLE plugin", ex);
          return Optional.<BookDraft>empty();
        });

    CompletableFuture<Optional> hardcoverFuture = CompletableFuture.supplyAsync(
            () -> pluginFactory.bySourcePlugin(BookSourcePlugin.HARDCOVER).getBookByTitle(title))
        .exceptionally(ex -> {
          log.error("Error fetching from HARDCOVER plugin", ex);
          return Optional.<BookDraft>empty();
        });

    // Wait to all for completion
    CompletableFuture.allOf(googleFuture, hardcoverFuture).join();

    //  Get results
    Optional<BookDraft> googleBookResult = googleFuture.join();
    Optional<BookDraft> hardcoverBookResult = hardcoverFuture.join();

    List<BookDraft> bookDrafts = new ArrayList<>();
    googleBookResult.ifPresent(bookDrafts::add);
    hardcoverBookResult.ifPresent(bookDrafts::add);

    return bookDrafts;
  }

  @Override
  public PageResult<BookDraft> searchDrafts(PageRequest pageOptions) {
    return PageResult.fromPage(bookDraftsRepository.findAll(pageOptions.withSort(
        Sort.by(Sort.Direction.DESC, BookDraftSort.TIMESTAMP.getPropertyName()))));
  }

  @Override
  public List<String> completeDrafts(List<String> draftIds) throws BatchLimitExceededException {

    List<BookDraft> drafts = bookDraftsRepository.findAllById(draftIds);

    // Move books to the catalog repository
    List<Book> newBooks = catalogService.addBooks(drafts.stream().map(d -> d.getBook()).toList());
    // Clean drafts
    bookDraftsRepository.deleteAll(drafts);

    return newBooks.stream().map(Book::getIsbn).toList();
  }

  @Override
  public List<String> discardDrafts(List<String> draftIds) throws BatchLimitExceededException {

    if (draftIds.size() > bookRetrievalProperties.getMaxBookDraftsBatchSize()) {
      throw new BatchLimitExceededException(bookRetrievalProperties.getMaxBookDraftsBatchSize());
    }

    List<BookDraft> drafts = bookDraftsRepository.findAllById(draftIds);
    List<String> discardedISBNs = drafts.stream().map(d -> d.getBook().getIsbn()).toList();

    bookDraftsRepository.deleteAll(drafts);

    return discardedISBNs;
  }
}
