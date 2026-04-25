package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.utils;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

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

}
