package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch;

import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import java.util.List;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookDraftsRepository extends ElasticsearchRepository<BookDraft, String> {

  @Override
  List<BookDraft> findAllById(Iterable<String> ids);

}
