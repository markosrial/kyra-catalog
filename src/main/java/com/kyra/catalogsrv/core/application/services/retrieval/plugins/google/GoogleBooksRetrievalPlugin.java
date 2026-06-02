package com.kyra.catalogsrv.core.application.services.retrieval.plugins.google;

import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalConfigProperties;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookDraftMapper;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBookSearch.GoogleBookSearchBuilder;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClient;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class GoogleBooksRetrievalPlugin implements BookRetrievalPlugin<GoogleBooksSearchParams> {

  private GoogleBooksAPIClient googleBooksAPIClient;

  private BookDraftMapper bookDraftMapper;

  private BookRetrievalConfigProperties config;

  @Override
  public BookSourcePlugin getSource() {
    return BookSourcePlugin.GOOGLE;
  }

  @Override
  public int maxPageSize() {
    return config.getGooglePageSize();
  }

  @Override
  public boolean supportsSearchParams(PluginSearchParams searchParams) {
    return searchParams instanceof GoogleBooksSearchParams;
  }

  @Override
  public List<BookDraft> findBooks(GoogleBooksSearchParams params, int page) {

    GoogleBookSearchBuilder searchBuilder = GoogleBookSearch.builder();

    if (params.getTitle() != null) {
      searchBuilder.title(params.getTitle());
    }

    if (params.getIsbn() != null) {
      searchBuilder.isbn(params.getIsbn());
    }

    if (params.getAuthor() != null) {
      searchBuilder.author(params.getAuthor());
    }

    if (params.getSubjects() != null) {
      searchBuilder.subjects(params.getSubjects().stream().map(Enum::name).toList());
    }

    if (params.getLanguage() != null) {
      searchBuilder.language(params.getLanguage().getLanguage());
    }

    searchBuilder.startIndex(page * maxPageSize())
        .maxResults(maxPageSize());

    List<GoogleVolumeDto> googleVolumes = googleBooksAPIClient.searchVolumes(searchBuilder.build());

    // Return empty list if no results (null or empty list)
    return Optional.ofNullable(bookDraftMapper.fromGoogleBooks(googleVolumes)).orElse(List.of());

  }

  @Override
  public Optional<BookDraft> getBookByISBN(String isbn) {

    if (isbn == null || isbn.isBlank()) {
      return Optional.empty();
    }

    List<GoogleVolumeDto> googleVolumes = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .isbn(isbn)
            .startIndex(0)
            .maxResults(1)
            .build());

    if (googleVolumes.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(bookDraftMapper.fromGoogleBook(googleVolumes.get(0)));
  }

  @Override
  public Optional<BookDraft> getBookByTitle(String title) {

    if (title == null || title.isBlank()) {
      return Optional.empty();
    }

    List<GoogleVolumeDto> googleVolumes = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .title(title)
            .startIndex(0)
            .maxResults(1)
            .build());

    if (googleVolumes.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(bookDraftMapper.fromGoogleBook(googleVolumes.get(0)));
  }

}
