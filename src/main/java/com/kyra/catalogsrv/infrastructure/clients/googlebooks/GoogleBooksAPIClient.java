package com.kyra.catalogsrv.infrastructure.clients.googlebooks;

import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.API_KEY;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.FILTER_CONCAT_DELIMITER;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.LANG_PARAM;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PAGINATION_SIZE;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PAGINATION_START;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PRINT_TYPE_BOOKS;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PRINT_TYPE_PARAM;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.QUERY_AUTHOR_FILTER;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.QUERY_ISBN_FILTER;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.QUERY_PARAM;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.QUERY_SUBJECT_FILTER;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.QUERY_TITLE_FILTER;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.VOLUMES_PATH;

import com.kyra.catalogsrv.infrastructure.clients.common.ClientConstants;
import com.kyra.catalogsrv.infrastructure.clients.configuration.RestClientProperties;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumesResponseDto;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

/**
 * Definition of Google Books API methods
 *
 * @see <a href="https://developers.google.com/books/docs/v1/reference/volumes">Google Book API -
 * Volume</a>
 */
@Component
public class GoogleBooksAPIClient {

  private final RestClientProperties clientProperties;
  private RestClient restClient;

  public GoogleBooksAPIClient(
      @Qualifier(ClientConstants.GOOGLE_BOOKS_REST_CLIENT) RestClient restClient,
      @Qualifier("googleBooksClientProperties") RestClientProperties clientProperties) {
    this.restClient = restClient;
    this.clientProperties = clientProperties;
  }

  public List<GoogleVolumeDto> searchVolumes(GoogleBookSearch search) {

    // GET - Search volumes
    GoogleVolumesResponseDto volumesList = restClient.get()
        .uri(uriBuilder -> {
          uriBuilder
              .path(VOLUMES_PATH)
              .queryParam(QUERY_PARAM, toFilterQueryString(search))
              .queryParam(PRINT_TYPE_PARAM, PRINT_TYPE_BOOKS)
              .queryParam(PAGINATION_START, search.getStartIndex())
              .queryParam(PAGINATION_SIZE, search.getMaxResults());

          if (!search.getLanguage().isBlank()) {
            uriBuilder.queryParam(LANG_PARAM, search.getLanguage());
          }

          withAPIKey(uriBuilder);

          return uriBuilder.build();
        })
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .body(GoogleVolumesResponseDto.class);

    if (volumesList == null || volumesList.getItems() == null) {
      return List.of();
    }

    return volumesList.getItems();

  }

  private UriBuilder withAPIKey(UriBuilder uriBuilder) {
    return uriBuilder.queryParam(API_KEY, clientProperties.getApiKey());
  }

  private String toFilterQueryString(GoogleBookSearch search) {

    if (search == null || !search.isFiltering()) {
      return "";
    }

    List<String> filters = new ArrayList<>();

    // Add title filter
    if (!search.getTitle().isBlank()) {
      filters.add(QUERY_TITLE_FILTER + formatFilterParamString(search.getTitle()));
    }

    // Add author filter
    if (!search.getAuthor().isBlank()) {
      filters.add(QUERY_AUTHOR_FILTER + formatFilterParamString(search.getAuthor()));
    }

    if (!search.getSubjects().isEmpty()) {
      filters.add(QUERY_SUBJECT_FILTER + formatFilterParamStringList(search.getSubjects()));
    }

    if (!search.getIsbn().isBlank()) {
      filters.add(QUERY_ISBN_FILTER + search.getIsbn());
    }

    return filters.stream().collect(Collectors.joining(FILTER_CONCAT_DELIMITER));

  }

  private String formatFilterParamString(@NotNull String value) {
    return value.replace(" ", FILTER_CONCAT_DELIMITER);
  }

  private String formatFilterParamStringList(@NotNull List<String> values) {
    return String.join(FILTER_CONCAT_DELIMITER,
        values.stream().map(value -> "\"" + value + "\"").toList());
  }


}
