package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.DateRangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookHighlights;
import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.BookSearchFacets;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.BookProps;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.ESQueryConstants;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.IndexNames;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.utils.ESSearchRequestUtils;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Repository;

@AllArgsConstructor
@Repository
public class CustomCatalogRepositoryImpl implements CustomCatalogRepository {

  private ElasticsearchOperations elasticsearchOperations;

  private ElasticsearchClient elasticsearchClient;

  @Override
  public Set<String> existentIsbns(List<String> isbns) {

    Criteria criteria = new Criteria(BookProps.ISBN).in(isbns);
    CriteriaQuery criteriaQuery = new CriteriaQuery(criteria);

    // Define to retrieve just the ISBN
    criteriaQuery.addSourceFilter(new FetchSourceFilter(new String[]{BookProps.ISBN}, null));

    return elasticsearchOperations
        .search(criteriaQuery, Book.class)
        .stream()
        .map(hit -> hit.getContent().getIsbn())
        .collect(Collectors.toSet());

  }

  @Override
  public Page<BookHit> search(CatalogSearchFilter filter, Pageable pageable) {

    BoolQuery.Builder boolQuery = QueryBuilders.bool();

    // Add the keywords to search
    if (filter.getKeywords() != null && !filter.getKeywords().isEmpty()) {
      boolQuery.must(QueryBuilders.multiMatch(mm -> mm
          .query(filter.getKeywords())
          .fields(BookProps.TITLE_TEXT + "^2", BookProps.SYNOPSIS + "^1",
              BookProps.AUTHORS_TEXT + "^1")
          .fuzziness(ESQueryConstants.FUZZINESS_AUTO_5_8)
          .prefixLength(2)
          .type(TextQueryType.MostFields))
      );
    }

    // Filter by authors
    if (filter.getAuthors() != null && !filter.getAuthors().isEmpty()) {
      boolQuery.filter(QueryBuilders.terms(t -> t
          .field(BookProps.AUTHORS)
          .terms(terms -> terms.value(filter.getAuthors().stream()
              .map(FieldValue::of)
              .toList()))
      ));
    }

    // Filter by genres
    if (filter.getGenres() != null && !filter.getGenres().isEmpty()) {
      boolQuery.filter(QueryBuilders.terms(t -> t
          .field(BookProps.GENRES)
          .terms(terms -> terms.value(filter.getGenres().stream()
              .map(FieldValue::of)
              .toList()))
      ));
    }

    // Filter by tropes
    if (filter.getTropes() != null && !filter.getTropes().isEmpty()) {
      boolQuery.filter(QueryBuilders.terms(t -> t
          .field(BookProps.TROPES)
          .terms(terms -> terms
              .value(filter.getTropes().stream()
                  .map(FieldValue::of)
                  .toList())
          )
      ));
    }

    // Filter by published dates
    if (filter.getFromDate() != null || filter.getToDate() != null) {

      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateFormat.date.getPattern());
      DateRangeQuery.Builder dateFilter = new DateRangeQuery.Builder().field(BookProps.PUBLISHED);

      if (filter.getFromDate() != null) {
        dateFilter.gte(filter.getFromDate().format(formatter));
      }

      if (filter.getToDate() != null) {
        dateFilter.lte(filter.getToDate().format(formatter));
      }

      boolQuery.filter(QueryBuilders.range(r -> r.date(dateFilter.build())));
    }

    // Run query
    SearchRequest.Builder searchRequest = new SearchRequest.Builder()
        .index(IndexNames.CATALOG)
        .query(boolQuery.build()._toQuery())
        .highlight(h -> h
            .preTags(ESQueryConstants.DEFAULT_PRE_TAGS)
            .postTags(ESQueryConstants.DEFAULT_POST_TAGS)
            .fields(BookProps.TITLE_TEXT, f -> f)
            .fields(BookProps.SYNOPSIS, f -> f))
        .from(pageable.getPageNumber() * pageable.getPageSize())
        .size(pageable.getPageSize());

    // If not sorted avoid adding any sort option to use the score sort
    if (pageable.getSort().isSorted()) {
      searchRequest.sort(ESSearchRequestUtils.toSortOptions(pageable));
    }

    SearchResponse<Book> response = null;
    try {
      response = elasticsearchClient.search(searchRequest.build(), Book.class);
    } catch (IOException e) {
      throw new ElasticQueryException(e);
    }

    // Get hits and transform to BookHit
    List<BookHit> results = response.hits().hits().stream()
        .map(hit -> {
          Book book = hit.source();
          Map<String, List<String>> highlightMap = hit.highlight();

          BookHighlights highlights = null;
          if (highlightMap != null) {
            highlights = new BookHighlights();
            if (highlightMap.containsKey(BookProps.TITLE_TEXT)) {
              highlights.setTitle(String.join(" ", highlightMap.get(BookProps.TITLE_TEXT)));
            }
            if (highlightMap.containsKey(BookProps.SYNOPSIS)) {
              highlights.setSynopsis(String.join(" ", highlightMap.get(BookProps.SYNOPSIS)));
            }
          }

          return BookHit.builder()
              .book(book)
              .highlights(highlights)
              .build();
        })
        .toList();

    return new PageImpl<>(results, pageable, response.hits().total().value());

  }

  @Override
  public List<String> autocompleteAuthors(String prefixName, int size) {

    // Skip with empty results when no prefix
    if (prefixName == null || prefixName.isEmpty()) {
      return List.of();
    }

    // Run suggester search
    String authorSuggestKey = "author-suggest";
    SearchResponse<Void> response;

    try {
      response = elasticsearchClient.search(searchRequest -> searchRequest
          .index(IndexNames.CATALOG)
          .suggest(sug -> sug
              .suggesters(authorSuggestKey, fieldSuggester -> fieldSuggester
                  .prefix(prefixName)
                  .completion(c -> c
                      .field(BookProps.AUTHORS_AUTOCOMPLETE)
                      .skipDuplicates(true)
                      .fuzzy(f -> f.fuzziness("AUTO:5,8"))
                      .size(size)
                  )
              )
          ), Void.class);
    } catch (IOException e) {
      throw new ElasticQueryException(e);
    }

    List<Suggestion<Void>> results = response.suggest().get(authorSuggestKey);
    return results.stream()
        .flatMap(sug -> sug.completion().options().stream())
        .map(sugOpt -> sugOpt.text()).toList();

  }

  @Override
  public BookSearchFacets getBookFacets(List<String> bookIds, int maxSize) {

    String authorsAggregationKey = "authors-agg";
    String genresAggregationKey = "genres-agg";
    String tropesAggregationKey = "tropes-agg";

    Query query = NativeQuery.builder()
        .withQuery(q -> q
            .terms(t -> t
                .field(BookProps.BOOK_ID)
                .terms(v -> v.value(
                    bookIds.stream().map(FieldValue::of).toList()
                ))
            )
        )
        .withMaxResults(0)
        .withAggregation(authorsAggregationKey, Aggregation.of(
            a -> a.terms(t -> t.field(BookProps.AUTHORS).size(maxSize))))
        .withAggregation(genresAggregationKey, Aggregation.of(
            a -> a.terms(t -> t.field(BookProps.GENRES).size(maxSize))))
        .withAggregation(tropesAggregationKey, Aggregation.of(
            a -> a.terms(t -> t.field(BookProps.TROPES).size(maxSize))))
        .build();

    SearchHits<Book> result = elasticsearchOperations.search(query, Book.class);

    result.getMaxScore();

    ElasticsearchAggregations aggregations = (ElasticsearchAggregations) result.getAggregations();

    return BookSearchFacets.builder()
        .authors(ESSearchRequestUtils.extractFacets(aggregations, authorsAggregationKey))
        .genres(ESSearchRequestUtils.extractFacets(aggregations, genresAggregationKey))
        .tropes(ESSearchRequestUtils.extractFacets(aggregations, tropesAggregationKey))
        .build();

  }

}
