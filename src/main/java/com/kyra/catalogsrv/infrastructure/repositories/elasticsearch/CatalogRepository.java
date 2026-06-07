package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CatalogRepository extends ElasticsearchRepository<Book, String>,
    CustomCatalogRepository {

  Optional<Book> findByIsbn(String isbn);

  Optional<Book> findByIsbnAndBookIdNot(String isbn, String bookId);

  @Query("""
      {
         "bool": {
            "filter": [
               {
                  "match": {
                     "authors": {
                        "query": "?0"
                     }
                  }
               }
            ]
         }
      }
      """)
  Page<Book> findBookByAuthors(String author, Pageable pageable);

}
