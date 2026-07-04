package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.utils;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.Aggregation;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregation;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;

public class ESSearchRequestUtils {

  private ESSearchRequestUtils() {
  }


  public static List<SortOptions> toSortOptions(Pageable pageable) {
    List<SortOptions> sortOptionsList = new ArrayList<>();

    for (Sort.Order order : pageable.getSort()) {
      SortOptions sortOptions = SortOptions.of(so -> so
          .field(fb -> fb
              .field(order.getProperty())
              .order(order.isAscending() ? SortOrder.Asc : SortOrder.Desc)
          )
      );

      sortOptionsList.add(sortOptions);
    }

    return sortOptionsList;

  }

  public static Map<String, Long> extractFacets(ElasticsearchAggregations aggregations,
      String name) {

    if (aggregations == null) {
      return Map.of();
    }

    ElasticsearchAggregation container = aggregations.get(name);

    if (container == null) {
      return Map.of();
    }

    Aggregation aggregate = container.aggregation();

    if (aggregate == null || aggregate.getAggregate() == null) {
      return Map.of();
    }

    return aggregate.getAggregate()
        .sterms()
        .buckets()
        .array()
        .stream()
        .collect(Collectors.toMap(
            b -> b.key().stringValue(),
            StringTermsBucket::docCount
        ));
  }

}
