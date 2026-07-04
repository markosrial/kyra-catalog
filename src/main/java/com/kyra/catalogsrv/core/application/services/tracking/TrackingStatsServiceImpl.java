package com.kyra.catalogsrv.core.application.services.tracking;

import com.kyra.catalogsrv.core.domain.catalog.BookSearchFacets;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStats;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.core.domain.tracking.projections.TrackerStatusAggregation;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.CatalogRepository;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.TrackersRepository;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TrackingStatsServiceImpl implements TrackingStatsService {

  private TrackersRepository trackersRepository;

  private CatalogRepository catalogRepository;

  @Override
  @Cacheable(value = "user-tracking-stats", key = "#username")
  public TrackerStats getUserTrackingStats(String username, int monthsBack) {

    LocalDate fromDate = LocalDate.now().minusMonths(monthsBack);

    // Statuses aggregation map
    List<TrackerStatusAggregation> statusAggregation = trackersRepository.countTrackerStatusByUsername(username, fromDate);
    Map<String, Long> statusMap =
        Arrays.stream(TrackerStatus.values())
            .collect(Collectors.toMap(
                Enum::name,
                status -> statusAggregation.stream()
                    .filter(a -> status.name().equals(a.getStatus()))
                    .map(TrackerStatusAggregation::getTotal)
                    .findFirst()
                    .orElse(0L)
            ));

    // Facets aggregation map
    List<String> bookIds = trackersRepository.getRecentActiveBooksByUsername(username, fromDate);
    BookSearchFacets facets = bookIds.isEmpty()
        ? BookSearchFacets.builder().build()
        : safeGetFacets(bookIds);

    return TrackerStats.builder()
        .statuses(statusMap)
        .authors(facets.getAuthors())
        .genres(facets.getGenres())
        .tropes(facets.getTropes())
        .fromDate(fromDate)
        .build();

  }

  private BookSearchFacets safeGetFacets(List<String> bookIds) {
    try {
      return catalogRepository.getBookFacets(bookIds, 10);
    } catch (Exception e) {
      return BookSearchFacets.builder().build();
    }
  }

}
