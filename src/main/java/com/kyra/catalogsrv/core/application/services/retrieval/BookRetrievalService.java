package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface BookRetrievalService {

  List<BookDraft> byISBN(String isbn);

  List<BookDraft> byTitle(String title);

  PageResult<BookDraft> searchDrafts(PageRequest pageOptions);

  List<String> completeDrafts(List<String> draftIds) throws BatchLimitExceededException;

  List<String> discardDrafts(List<String> draftIds) throws BatchLimitExceededException;

}
