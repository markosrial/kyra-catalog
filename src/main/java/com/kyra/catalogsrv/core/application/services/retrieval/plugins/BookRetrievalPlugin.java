package com.kyra.catalogsrv.core.application.services.retrieval.plugins;

import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import java.util.List;
import java.util.Optional;

public interface BookRetrievalPlugin<T extends PluginSearchParams> {

  BookSourcePlugin getSource();

  int maxPageSize();

  boolean supportsSearchParams(PluginSearchParams searchParams);

  List<BookDraft> findBooks(T searchParams, int page);

  Optional<BookDraft> getBookByISBN(String isbn);

  Optional<BookDraft> getBookByTitle(String title);

}
