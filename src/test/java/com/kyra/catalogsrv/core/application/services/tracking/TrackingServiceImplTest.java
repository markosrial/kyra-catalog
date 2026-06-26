package com.kyra.catalogsrv.core.application.services.tracking;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kyra.catalogsrv.configuration.repositories.PostgresConfiguration;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.UnmodifiableInstancePropertyException;
import com.kyra.catalogsrv.core.domain.tracking.BookFormat;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.CharacterRelationship;
import com.kyra.catalogsrv.core.domain.tracking.CriteriaRatings;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatusEvent;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerDatesException;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.TrackersRepository;
import com.kyra.catalogsrv.testutils.shared.AuditHandlerConfiguration;
import com.kyra.catalogsrv.testutils.testcontainers.PostgresSQLMixin;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@Import({TrackingServiceImpl.class, AuditHandlerConfiguration.class, PostgresConfiguration.class})
@ActiveProfiles({"test", "test-postgres"})
class TrackingServiceImplTest implements PostgresSQLMixin {

  private static final String USERNAME = "tester_main";

  private static final String SECOND_USERNAME = "tester_secondary";

  @Autowired
  private TrackingService trackingService;

  @Autowired
  private TrackersRepository trackersRepository;

  @Test
  void getBookFormats_Ok() {

    List<String> formats = trackingService.getBookFormats();

    assertIterableEquals(List.of("AUDIOBOOK", "EBOOK", "PRINTED"), formats);

  }

  @Test
  void getBookReactions_Ok() {

    List<BookReaction> reactions = trackingService.getBookReactions();

    assertIterableEquals(List.of(
        BookReaction.CRYING,
        BookReaction.HAPPY,
        BookReaction.LAUGHING,
        BookReaction.SAD,
        BookReaction.THINKING
    ), reactions);

  }

  @Test
  void getTrackerStatuses_Ok() {

    List<String> statuses = trackingService.getTrackerStatuses();

    assertIterableEquals(List.of("DROPPED", "FINISHED", "READING", "WANT_TO_READ"), statuses);

  }

  @Test
  void addTracker_WantToRead_Ok() throws DuplicatedInstancePropertyException {

    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1",
        TrackerStatus.WANT_TO_READ);

    Tracker result = trackingService.addTracker(USERNAME, tracker);

    assertEquals(USERNAME, result.getUsername());
    assertEquals("book-1", result.getBookId());
    assertEquals("Book 1", result.getBookTitle());
    assertEquals(BookFormat.EBOOK, result.getFormat());
    assertEquals(TrackerStatus.WANT_TO_READ, result.getStatus());
    assertEquals(4, result.getRating());
    assertEquals(5, result.getCriteriaRatings().getPlot());
    assertEquals(4, result.getCriteriaRatings().getEnding());
    assertEquals(3, result.getCriteriaRatings().getLove());
    assertEquals(BookReaction.HAPPY, result.getReaction());
    assertEquals("Character 1", result.getFavouriteCharacter());
    assertEquals("Character A", result.getFavouriteShip().getCharacterA());
    assertEquals("Character B", result.getFavouriteShip().getCharacterB());
    assertEquals(List.of("Chapter 1", "Chapter 2"), result.getFavouriteChapters());
    assertNull(result.getStartDate());
    assertNull(result.getDropDate());
    assertNull(result.getFinishDate());

    Tracker saved = trackersRepository.findByIdAndUsername(result.getId(), USERNAME).orElseThrow();
    assertEquals(1, saved.getHistory().size());
    assertEquals(TrackerStatus.WANT_TO_READ, saved.getHistory().get(0).getStatus());

  }

  @Test
  void addTracker_Reading_Ok() throws DuplicatedInstancePropertyException {

    LocalDate startDate = LocalDate.now().minusDays(5);
    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.READING);
    tracker.setStartDate(startDate);

    Tracker result = trackingService.addTracker(USERNAME, tracker);

    assertEquals(TrackerStatus.READING, result.getStatus());
    assertEquals(startDate, result.getStartDate());
    assertNull(result.getDropDate());
    assertNull(result.getFinishDate());

    Tracker saved = trackersRepository.findByIdAndUsername(result.getId(), USERNAME).orElseThrow();
    assertEquals(1, saved.getHistory().size());
    assertEquals(TrackerStatus.READING, saved.getHistory().get(0).getStatus());
    assertEquals(startDate, saved.getHistory().get(0).getDate());

  }

  @Test
  void addTracker_Finished_Ok() throws DuplicatedInstancePropertyException {

    LocalDate startDate = LocalDate.now().minusDays(10);
    LocalDate finishDate = LocalDate.now().minusDays(1);
    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.FINISHED);
    tracker.setStartDate(startDate);
    tracker.setFinishDate(finishDate);

    Tracker result = trackingService.addTracker(USERNAME, tracker);

    assertEquals(TrackerStatus.FINISHED, result.getStatus());
    assertEquals(startDate, result.getStartDate());
    assertEquals(finishDate, result.getFinishDate());
    assertNull(result.getDropDate());

    Tracker saved = trackersRepository.findByIdAndUsername(result.getId(), USERNAME).orElseThrow();
    assertEquals(2, saved.getHistory().size());
    assertEquals(TrackerStatus.FINISHED, saved.getHistory().get(0).getStatus());
    assertEquals(finishDate, saved.getHistory().get(0).getDate());
    assertEquals(TrackerStatus.READING, saved.getHistory().get(1).getStatus());
    assertEquals(startDate, saved.getHistory().get(1).getDate());

  }

  @Test
  void addTracker_Finished_InvalidDate() {

    LocalDate startDate = LocalDate.now().minusDays(1);
    LocalDate finishDate = LocalDate.now().minusDays(10);
    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.FINISHED);
    tracker.setStartDate(startDate);
    tracker.setFinishDate(finishDate);

    assertThrows(InvalidTrackerDatesException.class,
        () -> trackingService.addTracker(USERNAME, tracker));

  }

  @Test
  void addTracker_Dropped_Ok() throws DuplicatedInstancePropertyException {

    LocalDate startDate = LocalDate.now().minusDays(10);
    LocalDate dropDate = LocalDate.now().minusDays(2);
    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.DROPPED);
    tracker.setStartDate(startDate);
    tracker.setDropDate(dropDate);

    Tracker result = trackingService.addTracker(USERNAME, tracker);

    assertEquals(TrackerStatus.DROPPED, result.getStatus());
    assertEquals(startDate, result.getStartDate());
    assertEquals(dropDate, result.getDropDate());
    assertNull(result.getFinishDate());

    Tracker saved = trackersRepository.findByIdAndUsername(result.getId(), USERNAME).orElseThrow();
    assertEquals(2, saved.getHistory().size());
    assertEquals(TrackerStatus.DROPPED, saved.getHistory().get(0).getStatus());
    assertEquals(dropDate, saved.getHistory().get(0).getDate());
    assertEquals(TrackerStatus.READING, saved.getHistory().get(1).getStatus());
    assertEquals(startDate, saved.getHistory().get(1).getDate());

  }

  @Test
  void addTracker_Dropped_InvalidDate() {

    LocalDate startDate = LocalDate.now().minusDays(1);
    LocalDate dropDate = LocalDate.now().minusDays(10);
    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.DROPPED);
    tracker.setStartDate(startDate);
    tracker.setDropDate(dropDate);

    assertThrows(InvalidTrackerDatesException.class,
        () -> trackingService.addTracker(USERNAME, tracker));

  }

  @Test
  void addTracker_DuplicatedBookForUser() throws DuplicatedInstancePropertyException {

    trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    assertThrows(DuplicatedInstancePropertyException.class, () ->
        trackingService.addTracker(USERNAME,
            TrackerMixin.createTrackerSample("book-1", "Book 1 duplicated",
                TrackerStatus.WANT_TO_READ)));

  }

  @Test
  void addTracker_DifferentUsers_Ok() throws DuplicatedInstancePropertyException {

    trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    Tracker result = trackingService.addTracker(SECOND_USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    assertEquals(SECOND_USERNAME, result.getUsername());
    assertEquals("book-1", result.getBookId());

  }

  @Test
  void getBookTrackerStatus_Ok()
      throws DuplicatedInstancePropertyException, InstancePropertyNotFoundException {

    trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    TrackerStatus status = trackingService.getBookTrackerStatus(USERNAME, "book-1");
    assertEquals(TrackerStatus.WANT_TO_READ, status);

  }

  @Test
  void getBookTrackerStatus_NotFound() {

    assertThrows(InstancePropertyNotFoundException.class, () ->
        trackingService.getBookTrackerStatus(USERNAME, "non-existing-book"));

  }

  @Test
  void getTracker_Ok() throws DuplicatedInstancePropertyException, InstanceNotFoundException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    Tracker result = trackingService.getTracker(USERNAME, created.getId());

    assertEquals(created.getId(), result.getId());
    assertEquals(USERNAME, result.getUsername());
    assertEquals("book-1", result.getBookId());

  }

  @Test
  void getTracker_NotFound() throws DuplicatedInstancePropertyException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    assertThrows(InstanceNotFoundException.class, () ->
        trackingService.getTracker(SECOND_USERNAME, created.getId()));

  }

  @Test
  void getTrackerByBook_Ok()
      throws DuplicatedInstancePropertyException, InstancePropertyNotFoundException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    Tracker result = trackingService.getTrackerByBook(USERNAME, "book-1");

    assertEquals(created.getId(), result.getId());
    assertEquals(USERNAME, result.getUsername());
    assertEquals("book-1", result.getBookId());

  }

  @Test
  void getTrackerByBook_NotFound() {

    assertThrows(InstancePropertyNotFoundException.class, () ->
        trackingService.getTrackerByBook(USERNAME, "non-existing-book"));

  }


  @Test
  void updateTracker_Ok() throws InstancePropertyException, InstanceNotFoundException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    LocalDate startDate = LocalDate.now().minusDays(3);
    Tracker update = TrackerMixin.createTrackerSample("book-1", "Book 1 Updated",
        TrackerStatus.READING);
    update.setId(created.getId());
    update.setFormat(BookFormat.PRINTED);
    update.setRating(3);
    update.setCriteriaRatings(new CriteriaRatings(4, 3, null));
    update.setReaction(BookReaction.THINKING);
    update.setFavouriteCharacter("Updated Character");
    update.setFavouriteShip(new CharacterRelationship
        ("Updated A", "Updated B"));
    update.setFavouriteChapters(List.of("Chapter 10"));
    update.setStartDate(startDate);

    Tracker result = trackingService.updateTracker(USERNAME, update);

    assertEquals(created.getId(), result.getId());
    assertEquals("book-1", result.getBookId());
    assertEquals("Book 1 Updated", result.getBookTitle());
    assertEquals(BookFormat.PRINTED, result.getFormat());
    assertEquals(3, result.getRating());
    assertEquals(4, result.getCriteriaRatings().getPlot());
    assertEquals(3, result.getCriteriaRatings().getEnding());
    assertNull(result.getCriteriaRatings().getLove());
    assertEquals(BookReaction.THINKING, result.getReaction());
    assertEquals("Updated Character", result.getFavouriteCharacter());
    assertEquals("Updated A", result.getFavouriteShip().getCharacterA());
    assertEquals("Updated B", result.getFavouriteShip().getCharacterB());
    assertEquals(List.of("Chapter 10"), result.getFavouriteChapters());
    assertEquals(TrackerStatus.READING, result.getStatus());
    assertEquals(startDate, result.getStartDate());
    assertNull(result.getDropDate());
    assertNull(result.getFinishDate());

    Tracker saved = trackersRepository.findByIdAndUsername(created.getId(), USERNAME).orElseThrow();
    assertEquals(2, saved.getHistory().size());
    assertEquals(TrackerStatus.READING, saved.getHistory().get(0).getStatus());
    assertEquals(startDate, saved.getHistory().get(0).getDate());

    update.setBookTitle(null);
    result = trackingService.updateTracker(USERNAME, update);
    assertEquals("Book 1 Updated", result.getBookTitle());

  }

  @Test
  void updateTracker_UnmodifiableProperty()
      throws InstancePropertyException, InstanceNotFoundException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    LocalDate startDate = LocalDate.now().minusDays(3);
    Tracker update = TrackerMixin.createTrackerSample("book-unmodifiable", "Book 1 Updated",
        TrackerStatus.READING);
    update.setId(created.getId());

    assertThrows(UnmodifiableInstancePropertyException.class,
        () -> trackingService.updateTracker(USERNAME, update));

  }

  @Test
  void updateTracker_NotFound() {

    Tracker update = TrackerMixin.createTrackerSample("book-1", "Book 1",
        TrackerStatus.WANT_TO_READ);
    update.setId(999999);

    assertThrows(InstanceNotFoundException.class, () ->
        trackingService.updateTracker(USERNAME, update));

  }

  @Test
  void updateTracker_ChangeStatus()
      throws InstancePropertyException, InstanceNotFoundException {

    Tracker tracker = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.READING);
    tracker.setStartDate(LocalDate.parse("2025-10-10"));

    Tracker created = trackingService.addTracker(USERNAME, tracker);

    assertEquals(TrackerStatus.READING, created.getStatus());
    assertEquals(LocalDate.parse("2025-10-10"), created.getStartDate());
    assertNull(created.getDropDate());
    assertNull(created.getFinishDate());
    assertEquals(1, created.getHistory().size());
    TrackerStatusEvent createdEvent = created.getHistory().get(0);
    assertEquals(LocalDate.parse("2025-10-10"), createdEvent.getDate());
    assertEquals(TrackerStatus.READING, createdEvent.getStatus());
    assertEquals(1, createdEvent.getSequence());

    // Update status READING > READING (With new Date)
    Tracker updateParams = TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.READING);
    updateParams.setId(created.getId());
    updateParams.setStartDate(LocalDate.parse("2025-10-15"));

    Tracker updated = trackingService.updateTracker(USERNAME, updateParams);

    assertEquals(TrackerStatus.READING, updated.getStatus());
    assertEquals(LocalDate.parse("2025-10-15"), updated.getStartDate());
    assertNull(updated.getDropDate());
    assertNull(updated.getFinishDate());
    assertEquals(1, updated.getHistory().size());
    TrackerStatusEvent updated1stEvent = updated.getHistory().get(0);
    assertEquals(LocalDate.parse("2025-10-15"), updated1stEvent.getDate());
    assertEquals(TrackerStatus.READING, updated1stEvent.getStatus());
    assertEquals(1, updated1stEvent.getSequence());


    // Update status READING > DROPPED
    updateParams.setStatus(TrackerStatus.DROPPED);
    updateParams.setDropDate(LocalDate.parse("2025-10-17"));
    updated = trackingService.updateTracker(USERNAME, updateParams);

    assertEquals(TrackerStatus.DROPPED, updated.getStatus());
    assertEquals(LocalDate.parse("2025-10-15"), updated.getStartDate());
    assertEquals(LocalDate.parse("2025-10-17"), updated.getDropDate());
    assertNull(updated.getFinishDate());
    assertEquals(2, updated.getHistory().size());
    updated1stEvent = updated.getHistory().get(0);
    assertEquals(LocalDate.parse("2025-10-17"), updated1stEvent.getDate());
    assertEquals(TrackerStatus.DROPPED, updated1stEvent.getStatus());
    assertEquals(2, updated1stEvent.getSequence());
    TrackerStatusEvent updated2ndEvent = updated.getHistory().get(1);
    assertEquals(LocalDate.parse("2025-10-15"), updated2ndEvent.getDate());
    assertEquals(TrackerStatus.READING, updated2ndEvent.getStatus());
    assertEquals(1, updated2ndEvent.getSequence());


    // Update status DROPPED > FINISHED
    updateParams.setStatus(TrackerStatus.FINISHED);
    updateParams.setStartDate(LocalDate.parse("2025-10-20"));
    updateParams.setDropDate(null);
    updateParams.setFinishDate(LocalDate.parse("2025-11-01"));
    updated = trackingService.updateTracker(USERNAME, updateParams);

    assertEquals(TrackerStatus.FINISHED, updated.getStatus());
    assertEquals(LocalDate.parse("2025-10-20"), updated.getStartDate());
    assertNull(updated.getDropDate());
    assertEquals(LocalDate.parse("2025-11-01"), updated.getFinishDate());
    assertEquals(4, updated.getHistory().size());

    updated1stEvent = updated.getHistory().get(0);
    assertEquals(LocalDate.parse("2025-11-01"), updated1stEvent.getDate());
    assertEquals(TrackerStatus.FINISHED, updated1stEvent.getStatus());
    assertEquals(4, updated1stEvent.getSequence());
    updated2ndEvent = updated.getHistory().get(1);
    assertEquals(LocalDate.parse("2025-10-20"), updated2ndEvent.getDate());
    assertEquals(TrackerStatus.READING, updated2ndEvent.getStatus());
    assertEquals(3, updated2ndEvent.getSequence());
    TrackerStatusEvent updated3rdEvent = updated.getHistory().get(2);
    assertEquals(LocalDate.parse("2025-10-17"), updated3rdEvent.getDate());
    assertEquals(TrackerStatus.DROPPED, updated3rdEvent.getStatus());
    assertEquals(2, updated3rdEvent.getSequence());
    TrackerStatusEvent updated4thEvent = updated.getHistory().get(3);
    assertEquals(LocalDate.parse("2025-10-15"), updated4thEvent.getDate());
    assertEquals(TrackerStatus.READING, updated4thEvent.getStatus());
    assertEquals(1, updated4thEvent.getSequence());

  }

  @Test
  void discardTracker_Ok() throws DuplicatedInstancePropertyException, InstanceNotFoundException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    trackingService.discardTracker(USERNAME, created.getId());

    assertTrue(trackersRepository.findById(created.getId()).isEmpty());

  }

  @Test
  void discardTracker_NotFoundForUser() throws DuplicatedInstancePropertyException {

    Tracker created = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));

    assertThrows(InstanceNotFoundException.class, () ->
        trackingService.discardTracker(SECOND_USERNAME, created.getId()));

    assertTrue(trackersRepository.findById(created.getId()).isPresent());

  }


  @Test
  void searchTrackers_Ok() throws DuplicatedInstancePropertyException {

    Tracker tracker1 = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));
    Tracker tracker2 = trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-2", "Book 2", TrackerStatus.WANT_TO_READ));
    Tracker tracker3 = TrackerMixin.createTrackerSample("book-3", "Book 3", TrackerStatus.READING);
    tracker3.setStartDate(LocalDate.now().minusDays(3));
    trackingService.addTracker(USERNAME, tracker3);
    trackingService.addTracker(SECOND_USERNAME,
        TrackerMixin.createTrackerSample("book-4", "Book 4", TrackerStatus.WANT_TO_READ));

    PageResult<Tracker> result = trackingService.searchTrackers(
        USERNAME, TrackerStatus.WANT_TO_READ, PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertEquals(1, result.getTotalPages());
    assertEquals(2, result.getTotalElements());
    assertTrue(List.of(tracker1.getId(), tracker2.getId())
        .containsAll(result.getItems().stream().map(Tracker::getId).toList()));

  }

  @Test
  void searchTrackers_WithPagination_Ok() throws DuplicatedInstancePropertyException {

    trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-1", "Book 1", TrackerStatus.WANT_TO_READ));
    trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-2", "Book 2", TrackerStatus.WANT_TO_READ));
    trackingService.addTracker(USERNAME,
        TrackerMixin.createTrackerSample("book-3", "Book 3", TrackerStatus.WANT_TO_READ));

    PageResult<Tracker> result = trackingService.searchTrackers(
        USERNAME, TrackerStatus.WANT_TO_READ, PageRequest.of(0, 2));

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalPages());
    assertEquals(3, result.getTotalElements());

  }

}