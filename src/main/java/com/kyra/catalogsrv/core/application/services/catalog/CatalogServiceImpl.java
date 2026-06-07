package com.kyra.catalogsrv.core.application.services.catalog;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.BookSort;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.common.IdGeneratorUtils;
import com.kyra.catalogsrv.core.domain.common.PageOptions;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.i18n.I18NEntityConstants;
import com.kyra.catalogsrv.i18n.I18NPropertyConstants;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.CatalogRepository;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.BookProps;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class CatalogServiceImpl implements CatalogService {

  private CatalogRepository catalogRepository;

  private CatalogConfigProperties catalogProperties;

  @Override
  public List<String> getAllGenres() {
    return Arrays.stream(Genre.values()).map(Enum::name).sorted().toList();
  }

  @Override
  public List<String> getAllTropes() {
    return Arrays.stream(Trope.values()).map(Enum::name).sorted().toList();
  }

  @Override
  public Book addBook(Book book) throws DuplicatedInstancePropertyException {

    if (catalogRepository.findByIsbn(book.getIsbn()).isPresent()) {
      throw new DuplicatedInstancePropertyException(I18NEntityConstants.BOOK,
          I18NPropertyConstants.ISBN, book.getIsbn());
    }
    book.setBookId(IdGeneratorUtils.randomUUIDString());

    return catalogRepository.save(book);

  }

  @Override
  public List<Book> addBooks(List<Book> books) throws BatchLimitExceededException {

    if (books.size() > catalogProperties.getMaxAddBooksBatchSize()) {
      throw new BatchLimitExceededException(catalogProperties.getMaxAddBooksBatchSize());
    }

    // Check already existent records.
    Set<String> existentBooks = catalogRepository.existentIsbns(
        books.stream().map(Book::getIsbn).toList()
    );

    if (!existentBooks.isEmpty()) {
      log.info(
          "Catalog contains existent records sharing the same ISBN (count: {}). New entries with those ISBNs will be ignored in the process.",
          existentBooks.size());
      log.debug("ISBNs detailed: {}.", existentBooks);
    }

    // Retain only books that doesn't match their isbn with none from the existent book list
    books = books.stream().filter(b -> !existentBooks.contains(b.getIsbn())).toList();
    books.forEach(b -> b.setBookId(IdGeneratorUtils.randomUUIDString()));

    return Streamable.of(catalogRepository.saveAll(books)).toList();

  }

  @Override
  public Book updateBook(Book updatedBook) throws InstanceException {

    Book book = this.getBook(updatedBook.getBookId());

    // Check if there is another book with different id but the same isbn
    // This avoids any problems when updating the isbn updatedBook, and it was already taken by another record
    if (catalogRepository.findByIsbnAndBookIdNot(updatedBook.getIsbn(), updatedBook.getBookId())
        .isPresent()) {
      throw new DuplicatedInstancePropertyException(I18NEntityConstants.BOOK,
          I18NPropertyConstants.ISBN, updatedBook.getIsbn());
    }

    // Update existent updatedBook values
    book.setTitle(updatedBook.getTitle());
    book.setIsbn(updatedBook.getIsbn());
    book.setAuthors(updatedBook.getAuthors());
    book.setGenres(updatedBook.getGenres());
    book.setTropes(updatedBook.getTropes());
    book.setPublished(updatedBook.getPublished());
    book.setNumPages(updatedBook.getNumPages());
    book.setSynopsis(updatedBook.getSynopsis());
    book.setImageLink(updatedBook.getImageLink());

    return catalogRepository.save(book);

  }

  @Override
  public Book getBook(String id) throws InstanceNotFoundException {
    return catalogRepository.findById(id)
        .orElseThrow(() -> new InstanceNotFoundException(I18NEntityConstants.BOOK, id));
  }


  @Override
  public Book getBookByISBN(String isbn) throws InstancePropertyNotFoundException {
    return catalogRepository.findByIsbn(isbn).orElseThrow(
        () -> new InstancePropertyNotFoundException(I18NEntityConstants.BOOK,
            I18NPropertyConstants.ISBN, isbn));
  }

  @Override
  public PageResult<Book> getLastPublishedBooks(PageRequest pageOptions) {
    return PageResult.fromPage(
        catalogRepository.findAll(pageOptions.withSort(Sort.Direction.DESC, BookProps.PUBLISHED)));
  }

  @Override
  public PageResult<BookHit> searchBooks(CatalogSearchFilter filters, PageRequest pageOptions) {

    Page<BookHit> result = catalogRepository.search(filters, pageOptions);
    return PageResult.fromPage(result);

  }

  @Override
  public List<String> autocompleteAuthors(String prefixName, int size) {
    return catalogRepository.autocompleteAuthors(prefixName, size);
  }

  @Override
  public PageResult<Book> getAuthorBooks(String author, PageOptions<BookSort> pageOptions) {

    Page<Book> result = catalogRepository.findBookByAuthors(author, pageOptions.toPageable());
    return PageResult.fromPage(result);

  }

}
