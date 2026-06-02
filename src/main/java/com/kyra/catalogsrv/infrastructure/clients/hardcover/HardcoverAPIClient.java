package com.kyra.catalogsrv.infrastructure.clients.hardcover;

import com.kyra.catalogsrv.infrastructure.clients.common.ClientConstants;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverSearchResultDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;

/**
 * Definition of HardCover API methods
 *
 * @see <a href="https://docs.hardcover.app/api/getting-started/">Hardcover API Docs</a>
 */
@Component
public class HardcoverAPIClient {

  // Field weights map
  private static final Map<String, Integer> FIELDS_WEIGHTS = Map.of(
      HardcoverAPIConstants.BOOK_TITLE, 5,
      HardcoverAPIConstants.BOOK_ISBNS, 5,
      HardcoverAPIConstants.BOOK_AUTHOR_NAMES, 3,
      HardcoverAPIConstants.BOOK_GENRES, 3,
      HardcoverAPIConstants.BOOK_SERIES_NAMES, 2,
      HardcoverAPIConstants.BOOK_ALTERNATIVE_TITLES, 2
  );
  private HttpSyncGraphQlClient graphQLClient;

  public HardcoverAPIClient(
      @Qualifier(ClientConstants.HARDCOVER_GRAPH_QL_CLIENT) HttpSyncGraphQlClient graphQLClient) {
    this.graphQLClient = graphQLClient;
  }

  public List<HardcoverBookDto> searchBooks(HardcoverBookSearch search) {

    String document = """
        query SearchBooks(
            $query: String!
            $query_type: String!
            $page: Int = 1
            $per_page: Int
            $sort: String
            $fields: String
            $weights: String
        ) {
            search(
                query: $query
                query_type: $query_type
                page: $page
                per_page: $per_page
                sort: $sort
                fields: $fields
                weights: $weights
                typos: "2"
            ) {
                results
            }
        }
        """;

    // Prepare search params
    Map<String, Object> searchParams = new HashMap<>();
    searchParams.put("query", search.getQuery());
    searchParams.put("query_type", "Book");
    searchParams.put("page", search.getPage() + 1); // Starts from 1
    searchParams.put("per_page", search.getPerPage());
    searchParams.put("sort", "_text_match:desc");
    // Add fields and weights if needed
    searchParams.putAll(getFieldSearchParams(search.getFields()));

    HardcoverSearchResultDto searchResult = graphQLClient.document(document)
        .variables(searchParams)
        .retrieveSync("search")
        .toEntity(HardcoverSearchResultDto.class);

    return searchResult.getResults()
        .getHits()
        .stream().map(h -> h.getBook())
        .toList();
  }

  private Map<String, Object> getFieldSearchParams(List<String> fields) {

    if (fields == null) {
      return Map.of();
    }

    List<String> queryFields = new ArrayList<>();
    List<Integer> queryWeights = new ArrayList<>();

    for (String field : fields.stream().sorted().toList()) {
      if (FIELDS_WEIGHTS.containsKey(field)) {
        queryFields.add(field);
        queryWeights.add(FIELDS_WEIGHTS.get(field));
      }
    }

    if (queryFields.isEmpty()) {
      return Map.of();
    }

    Map<String, Object> queryMap = new HashMap<>();
    queryMap.put("fields", String.join(",", queryFields));
    queryMap.put("weights", String.join(",", queryWeights.stream().map(String::valueOf).toList()));

    return queryMap;
  }

}
