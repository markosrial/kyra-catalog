package com.kyra.catalogsrv.core.application.services.tracking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStats;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.CatalogRepository;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.TrackersRepository;
import com.kyra.catalogsrv.testutils.testcontainers.ElasticsearchMixin;
import com.kyra.catalogsrv.testutils.testcontainers.PostgresSQLMixin;
import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
@ActiveProfiles({"test", "test-postgres"})
class TrackingStatsServiceImplTest implements ElasticsearchMixin, PostgresSQLMixin {

  private static final String USERNAME = "tester_main";

  private static final String SECOND_USERNAME = "tester_secondary";

  @Autowired
  private TrackingService trackingService;

  @Autowired
  private TrackingStatsService trackingStatsService;

  @Autowired
  private TrackersRepository trackersRepository;

  @Autowired
  private CatalogRepository catalogRepository;

  @Autowired
  private ElasticsearchOperations elasticsearchOperations;

  @Autowired
  private CacheManager cacheManager;

  @Resource
  private ResourceLoader resourceLoader;

  @BeforeEach
  void setUp() throws IOException {

    // Cache setup
    cacheManager.getCacheNames()
        .forEach(cacheName -> cacheManager.getCache(cacheName).clear());

    // Elasticsearch setup
    IndexOperations indexOps = elasticsearchOperations.indexOps(Book.class);

    String mapping = resourceLoader.getResource("classpath:elasticsearch/catalog-index.json")
        .getContentAsString(StandardCharsets.UTF_8);

    indexOps.delete();
    indexOps.create();
    indexOps.putMapping(Document.parse(mapping));

    trackersRepository.deleteAll();

  }

  @Test
  void getUserTrackingStats_Ok() throws DuplicatedInstancePropertyException {

    LocalDate fromDate = LocalDate.now().minusMonths(12);

    saveCatalogBooks();

    Tracker wantToRead = TrackerMixin.createTrackerSample("book-1", "Book 1",
        TrackerStatus.WANT_TO_READ);
    trackingService.addTracker(USERNAME, wantToRead);

    Tracker reading = TrackerMixin.createTrackerSample("book-2", "Book 2",
        TrackerStatus.READING);
    reading.setStartDate(LocalDate.now().minusDays(3));
    trackingService.addTracker(USERNAME, reading);

    Tracker finished = TrackerMixin.createTrackerSample("book-3", "Book 3",
        TrackerStatus.FINISHED);
    finished.setStartDate(LocalDate.now().minusDays(10));
    finished.setFinishDate(LocalDate.now().minusDays(1));
    trackingService.addTracker(USERNAME, finished);

    Tracker dropped = TrackerMixin.createTrackerSample("book-4", "Book 4",
        TrackerStatus.DROPPED);
    dropped.setStartDate(LocalDate.now().minusDays(20));
    dropped.setDropDate(LocalDate.now().minusDays(5));
    trackingService.addTracker(USERNAME, dropped);

    Tracker secondUserReading = TrackerMixin.createTrackerSample("book-5", "Book 5",
        TrackerStatus.READING);
    secondUserReading.setStartDate(LocalDate.now().minusDays(2));
    trackingService.addTracker(SECOND_USERNAME, secondUserReading);

    TrackerStats result = trackingStatsService.getUserTrackingStats(USERNAME, 12);

    assertEquals(fromDate, result.getFromDate());

    assertEquals(1L, result.getStatuses().get("WANT_TO_READ"));
    assertEquals(1L, result.getStatuses().get("READING"));
    assertEquals(1L, result.getStatuses().get("FINISHED"));
    assertEquals(1L, result.getStatuses().get("DROPPED"));

    assertEquals(2L, result.getAuthors().get("Brandon Sanderson"));
    assertEquals(1L, result.getAuthors().get("Robin Hobb"));

    assertEquals(2L, result.getGenres().get("FANTASY"));
    assertEquals(1L, result.getGenres().get("WAR"));
    assertEquals(1L, result.getGenres().get("ROMANCE"));

    assertEquals(2L, result.getTropes().get("HEROES_JOURNEY"));
    assertEquals(1L, result.getTropes().get("THE_CHOSEN_ONE"));
    assertEquals(1L, result.getTropes().get("ENEMIES_TO_LOVERS"));

  }

  @Test
  void getUserTrackingStats_NoTrackers() {

    LocalDate fromDate = LocalDate.now().minusMonths(12);

    saveCatalogBooks();

    TrackerStats result = trackingStatsService.getUserTrackingStats(USERNAME, 12);

    assertEquals(fromDate, result.getFromDate());

    assertEquals(0L, result.getStatuses().get("WANT_TO_READ"));
    assertEquals(0L, result.getStatuses().get("READING"));
    assertEquals(0L, result.getStatuses().get("FINISHED"));
    assertEquals(0L, result.getStatuses().get("DROPPED"));

    assertTrue(result.getAuthors().isEmpty());
    assertTrue(result.getGenres().isEmpty());
    assertTrue(result.getTropes().isEmpty());

  }

  @Test
  void getUserTrackingStats_InactiveTrackers()
      throws DuplicatedInstancePropertyException {

    LocalDate fromDate = LocalDate.now().minusMonths(12);

    saveCatalogBooks();

    Tracker wantToRead = TrackerMixin.createTrackerSample("book-1", "Book 1",
        TrackerStatus.WANT_TO_READ);
    trackingService.addTracker(USERNAME, wantToRead);

    Tracker dropped = TrackerMixin.createTrackerSample("book-4", "Book 4",
        TrackerStatus.DROPPED);
    dropped.setStartDate(LocalDate.now().minusDays(20));
    dropped.setDropDate(LocalDate.now().minusDays(5));
    trackingService.addTracker(USERNAME, dropped);

    TrackerStats result = trackingStatsService.getUserTrackingStats(USERNAME, 12);

    assertEquals(fromDate, result.getFromDate());

    assertEquals(1L, result.getStatuses().get("WANT_TO_READ"));
    assertEquals(0L, result.getStatuses().get("READING"));
    assertEquals(0L, result.getStatuses().get("FINISHED"));
    assertEquals(1L, result.getStatuses().get("DROPPED"));

    assertTrue(result.getAuthors().isEmpty());
    assertTrue(result.getGenres().isEmpty());
    assertTrue(result.getTropes().isEmpty());

  }

  @Test
  void getUserTrackingStats_OldTrackingEvents() throws DuplicatedInstancePropertyException {

    LocalDate fromDate = LocalDate.now().minusMonths(1);

    saveCatalogBooks();

    Tracker recentReading = TrackerMixin.createTrackerSample("book-2", "Book 2",
        TrackerStatus.READING);
    recentReading.setStartDate(LocalDate.now().minusDays(5));
    trackingService.addTracker(USERNAME, recentReading);

    Tracker oldReading = TrackerMixin.createTrackerSample("book-3", "Book 3",
        TrackerStatus.READING);
    oldReading.setStartDate(LocalDate.now().minusMonths(2));
    trackingService.addTracker(USERNAME, oldReading);

    TrackerStats result = trackingStatsService.getUserTrackingStats(USERNAME, 1);

    assertEquals(fromDate, result.getFromDate());

    assertEquals(0L, result.getStatuses().get("WANT_TO_READ"));
    assertEquals(1L, result.getStatuses().get("READING"));
    assertEquals(0L, result.getStatuses().get("FINISHED"));
    assertEquals(0L, result.getStatuses().get("DROPPED"));

    assertEquals(1L, result.getAuthors().get("Brandon Sanderson"));
    assertEquals(1L, result.getGenres().get("FANTASY"));
    assertEquals(1L, result.getTropes().get("HEROES_JOURNEY"));

  }

  @Test
  void getUserTrackingStats_TrackersWithBookNonExistent()
      throws DuplicatedInstancePropertyException {

    LocalDate fromDate = LocalDate.now().minusMonths(12);

    saveCatalogBooks();

    Tracker reading = TrackerMixin.createTrackerSample("non-existing-book", "Unknown Book",
        TrackerStatus.READING);
    reading.setStartDate(LocalDate.now().minusDays(3));
    trackingService.addTracker(USERNAME, reading);

    TrackerStats result = trackingStatsService.getUserTrackingStats(USERNAME, 12);

    assertEquals(fromDate, result.getFromDate());

    assertEquals(0L, result.getStatuses().get("WANT_TO_READ"));
    assertEquals(1L, result.getStatuses().get("READING"));
    assertEquals(0L, result.getStatuses().get("FINISHED"));
    assertEquals(0L, result.getStatuses().get("DROPPED"));

    assertTrue(result.getAuthors().isEmpty());
    assertTrue(result.getGenres().isEmpty());
    assertTrue(result.getTropes().isEmpty());

  }

  private void saveCatalogBooks() {

    catalogRepository.saveAll(List.of(
        Book.builder()
            .bookId("book-1")
            .isbn("9781111111111")
            .title("Book 1")
            .authors(List.of("Ignored Author"))
            .genres(List.of(Genre.HORROR))
            .tropes(List.of(Trope.REVENGE))
            .published(LocalDate.parse("2025-01-01"))
            .build(),
        Book.builder()
            .bookId("book-2")
            .isbn("9782222222222")
            .title("Book 2")
            .authors(List.of("Brandon Sanderson"))
            .genres(List.of(Genre.FANTASY))
            .tropes(List.of(Trope.HEROES_JOURNEY))
            .published(LocalDate.parse("2025-01-02"))
            .build(),
        Book.builder()
            .bookId("book-3")
            .isbn("9783333333333")
            .title("Book 3")
            .authors(List.of("Brandon Sanderson", "Robin Hobb"))
            .genres(List.of(Genre.FANTASY, Genre.WAR, Genre.ROMANCE))
            .tropes(List.of(Trope.HEROES_JOURNEY, Trope.THE_CHOSEN_ONE,
                Trope.ENEMIES_TO_LOVERS))
            .published(LocalDate.parse("2025-01-03"))
            .build(),
        Book.builder()
            .bookId("book-4")
            .isbn("9784444444444")
            .title("Book 4")
            .authors(List.of("Ignored Dropped Author"))
            .genres(List.of(Genre.CRIME))
            .tropes(List.of(Trope.BETRAYAL))
            .published(LocalDate.parse("2025-01-04"))
            .build(),
        Book.builder()
            .bookId("book-5")
            .isbn("9785555555555")
            .title("Book 5")
            .authors(List.of("Ignored Second User Author"))
            .genres(List.of(Genre.SCI_FI))
            .tropes(List.of(Trope.TIME_TRAVEL))
            .published(LocalDate.parse("2025-01-05"))
            .build()
    ));

    elasticsearchOperations.indexOps(Book.class).refresh();

  }

}