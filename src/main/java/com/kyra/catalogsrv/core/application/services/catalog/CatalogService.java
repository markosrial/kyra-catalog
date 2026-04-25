package com.kyra.catalogsrv.core.application.services.catalog;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.BookSort;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import com.kyra.catalogsrv.core.domain.common.PageOptions;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface CatalogService {

  List<String> getAllGenres();

  List<String> getAllTropes();

  Book addBook(Book book) throws DuplicatedInstancePropertyException;

  List<Book> addBooks(List<Book> book) throws BatchLimitExceededException;

  Book updateBook(Book updatedBook) throws InstanceException;

  Book getBook(String id) throws InstanceNotFoundException;

  Book getBookByISBN(String isbn) throws InstancePropertyNotFoundException;

  PageResult<Book> getLastPublishedBooks(PageRequest pageOptions);

  PageResult<BookHit> searchBooks(CatalogSearchFilter filters, PageRequest pageOptions);

  List<String> autocompleteAuthors(String prefixName, int size);

  PageResult<Book> getAuthorBooks(String author, PageOptions<BookSort> pageOptions);

}
