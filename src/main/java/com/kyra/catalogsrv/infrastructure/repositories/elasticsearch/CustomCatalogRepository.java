package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch;

import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.BookSearchFacets;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomCatalogRepository {

  /**
   * Get the existent stored isbns from a list of isbns.
   *
   * @param isbns the isbn list to check
   * @return the stored isbns
   */
  Set<String> existentIsbns(List<String> isbns);

  /**
   * Search books applying the defined filters
   *
   * @return the list of matching books, ordered by coincidence score
   */
  Page<BookHit> search(CatalogSearchFilter filter, Pageable pageable);

  /**
   * Search authors by some prefix text.
   *
   * @param prefixName the prefix author name
   * @return the slice of matching authors
   */
  List<String> autocompleteAuthors(String prefixName, int size);

  /**
   * Get the book facets for a list of book ids.
   *
   * @param bookIds the book ids
   * @param maxSize the max siz results for each facet
   * @return facets aggregation
   */
  BookSearchFacets getBookFacets(List<String> bookIds, int maxSize);

}
