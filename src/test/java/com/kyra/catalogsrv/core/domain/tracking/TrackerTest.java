package com.kyra.catalogsrv.core.domain.tracking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerCommandException;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerDatesException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TrackerTest {

  @Test
  void applyTrackerStatus_NullCommand() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    assertThrows(InvalidTrackerCommandException.class,
        () -> tracker.applyTrackerStatus(null));

  }

  @Test
  void applyTrackerStatus_NullStatus() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    TrackerStatusCommand command = TrackerStatusCommand.builder()
        .build();

    assertThrows(InvalidTrackerCommandException.class,
        () -> tracker.applyTrackerStatus(command));

  }

  @Test
  void applyTrackerStatus_WantToRead_NoHistory() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .build());

    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getStatus());
    assertNull(tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertNull(tracker.getFinishDate());

    assertEquals(1, tracker.getHistory().size());
    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getHistory().get(0).getStatus());
    assertEquals(LocalDate.now(), tracker.getHistory().get(0).getDate());
    assertEquals(1, tracker.getHistory().get(0).getSequence());

  }

  @Test
  void applyTrackerStatus_WantToRead_NullHistory() {

    Tracker tracker = Tracker.builder()
        .history(null)
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .build());

    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getStatus());
    assertEquals(1, tracker.getHistory().size());
    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getHistory().get(0).getStatus());

  }

  @Test
  void applyTrackerStatus_WantToRead_LastEventDifferent() {

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.READING)
        .startDate(LocalDate.parse("2025-01-01"))
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.READING, LocalDate.parse("2025-01-01"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .build());

    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getStatus());
    assertNull(tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertNull(tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getHistory().get(0).getStatus());
    assertEquals(2, tracker.getHistory().get(0).getSequence());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());

  }

  @Test
  void applyTrackerStatus_WantToRead_LastEventSame() {

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .startDate(LocalDate.parse("2025-01-01"))
        .dropDate(LocalDate.parse("2025-01-02"))
        .finishDate(LocalDate.parse("2025-01-03"))
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.WANT_TO_READ, LocalDate.parse("2025-01-01"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .build());

    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getStatus());
    assertNull(tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertNull(tracker.getFinishDate());
    assertEquals(1, tracker.getHistory().size());

  }

  @Test
  void applyTrackerStatus_Reading_NoHistory() {

    LocalDate startDate = LocalDate.parse("2025-01-01");

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.READING)
        .startDate(startDate)
        .build());

    assertEquals(TrackerStatus.READING, tracker.getStatus());
    assertEquals(startDate, tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertNull(tracker.getFinishDate());

    assertEquals(1, tracker.getHistory().size());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(0).getStatus());
    assertEquals(startDate, tracker.getHistory().get(0).getDate());
    assertEquals(1, tracker.getHistory().get(0).getSequence());

  }

  @Test
  void applyTrackerStatus_Reading_NullHistory() {

    LocalDate startDate = LocalDate.parse("2025-01-01");

    Tracker tracker = Tracker.builder()
        .history(null)
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.READING)
        .startDate(startDate)
        .build());

    assertEquals(TrackerStatus.READING, tracker.getStatus());
    assertEquals(startDate, tracker.getStartDate());
    assertEquals(1, tracker.getHistory().size());

  }

  @Test
  void applyTrackerStatus_Reading_LastEventDifferent() {

    LocalDate startDate = LocalDate.parse("2025-01-02");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.WANT_TO_READ, LocalDate.parse("2025-01-01"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.READING)
        .startDate(startDate)
        .build());

    assertEquals(TrackerStatus.READING, tracker.getStatus());
    assertEquals(startDate, tracker.getStartDate());
    assertEquals(2, tracker.getHistory().size());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(0).getStatus());
    assertEquals(startDate, tracker.getHistory().get(0).getDate());
    assertEquals(2, tracker.getHistory().get(0).getSequence());

  }

  @Test
  void applyTrackerStatus_Reading_LastEventSameAndDateChanged() {

    LocalDate originalStartDate = LocalDate.parse("2025-01-01");
    LocalDate newStartDate = LocalDate.parse("2025-01-03");

    TrackerStatusEvent readingEvent = createEvent(TrackerStatus.READING, originalStartDate, 1);

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.READING)
        .startDate(originalStartDate)
        .history(new ArrayList<>(List.of(readingEvent)))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.READING)
        .startDate(newStartDate)
        .build());

    assertEquals(TrackerStatus.READING, tracker.getStatus());
    assertEquals(newStartDate, tracker.getStartDate());
    assertEquals(1, tracker.getHistory().size());
    assertEquals(newStartDate, tracker.getHistory().get(0).getDate());

  }

  @Test
  void applyTrackerStatus_Reading_ThrowsNullPointerException() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    assertThrows(NullPointerException.class,
        () -> tracker.applyTrackerStatus(TrackerStatusCommand.builder()
            .status(TrackerStatus.READING)
            .build()));

  }

  @Test
  void applyTrackerStatus_Dropped_NoHistory() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate dropDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.DROPPED)
        .startDate(startDate)
        .dropDate(dropDate)
        .build());

    assertEquals(TrackerStatus.DROPPED, tracker.getStatus());
    assertEquals(startDate, tracker.getStartDate());
    assertEquals(dropDate, tracker.getDropDate());
    assertNull(tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(TrackerStatus.DROPPED, tracker.getHistory().get(0).getStatus());
    assertEquals(dropDate, tracker.getHistory().get(0).getDate());
    assertEquals(2, tracker.getHistory().get(0).getSequence());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());
    assertEquals(startDate, tracker.getHistory().get(1).getDate());
    assertEquals(1, tracker.getHistory().get(1).getSequence());

  }

  @Test
  void applyTrackerStatus_Dropped_WithReadingEvent() {

    LocalDate originalStartDate = LocalDate.parse("2025-01-01");
    LocalDate newStartDate = LocalDate.parse("2025-01-02");
    LocalDate dropDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.READING)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.READING, originalStartDate, 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.DROPPED)
        .startDate(newStartDate)
        .dropDate(dropDate)
        .build());

    assertEquals(TrackerStatus.DROPPED, tracker.getStatus());
    assertEquals(newStartDate, tracker.getStartDate());
    assertEquals(dropDate, tracker.getDropDate());
    assertNull(tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(TrackerStatus.DROPPED, tracker.getHistory().get(0).getStatus());
    assertEquals(dropDate, tracker.getHistory().get(0).getDate());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());
    assertEquals(newStartDate, tracker.getHistory().get(1).getDate());

  }

  @Test
  void applyTrackerStatus_Dropped_WithNonReadingEvent() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate dropDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.WANT_TO_READ, LocalDate.parse("2024-12-31"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.DROPPED)
        .startDate(startDate)
        .dropDate(dropDate)
        .build());

    assertEquals(TrackerStatus.DROPPED, tracker.getStatus());
    assertEquals(3, tracker.getHistory().size());
    assertEquals(TrackerStatus.DROPPED, tracker.getHistory().get(0).getStatus());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());
    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getHistory().get(2).getStatus());

  }

  @Test
  void applyTrackerStatus_Dropped_WithMatchingHistory() {

    LocalDate originalStartDate = LocalDate.parse("2025-01-01");
    LocalDate originalDropDate = LocalDate.parse("2025-01-05");
    LocalDate newStartDate = LocalDate.parse("2025-01-02");
    LocalDate newDropDate = LocalDate.parse("2025-01-06");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.DROPPED)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.DROPPED, originalDropDate, 2),
            createEvent(TrackerStatus.READING, originalStartDate, 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.DROPPED)
        .startDate(newStartDate)
        .dropDate(newDropDate)
        .build());

    assertEquals(TrackerStatus.DROPPED, tracker.getStatus());
    assertEquals(newStartDate, tracker.getStartDate());
    assertEquals(newDropDate, tracker.getDropDate());
    assertNull(tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(newDropDate, tracker.getHistory().get(0).getDate());
    assertEquals(newStartDate, tracker.getHistory().get(1).getDate());

  }

  @Test
  void applyTrackerStatus_Dropped_WithMatchingHistoryAndSameDates() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate dropDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.DROPPED)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.DROPPED, dropDate, 2),
            createEvent(TrackerStatus.READING, startDate, 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.DROPPED)
        .startDate(startDate)
        .dropDate(dropDate)
        .build());

    assertEquals(TrackerStatus.DROPPED, tracker.getStatus());
    assertEquals(2, tracker.getHistory().size());
    assertEquals(dropDate, tracker.getHistory().get(0).getDate());
    assertEquals(startDate, tracker.getHistory().get(1).getDate());

  }

  @Test
  void applyTrackerStatus_Dropped_WithNonMatchingHistory() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate dropDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.FINISHED)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.FINISHED, LocalDate.parse("2025-01-03"), 2),
            createEvent(TrackerStatus.WANT_TO_READ, LocalDate.parse("2024-12-31"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.DROPPED)
        .startDate(startDate)
        .dropDate(dropDate)
        .build());

    assertEquals(TrackerStatus.DROPPED, tracker.getStatus());
    assertEquals(4, tracker.getHistory().size());
    assertEquals(TrackerStatus.DROPPED, tracker.getHistory().get(0).getStatus());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());

  }

  @Test
  void applyTrackerStatus_Dropped_InvalidDate() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    assertThrows(InvalidTrackerDatesException.class,
        () -> tracker.applyTrackerStatus(TrackerStatusCommand.builder()
            .status(TrackerStatus.DROPPED)
            .startDate(LocalDate.parse("2025-01-05"))
            .dropDate(LocalDate.parse("2025-01-01"))
            .build()));

  }

  @Test
  void applyTrackerStatus_Dropped_SameDateInvalid() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    assertThrows(InvalidTrackerDatesException.class,
        () -> tracker.applyTrackerStatus(TrackerStatusCommand.builder()
            .status(TrackerStatus.DROPPED)
            .startDate(LocalDate.parse("2025-01-01"))
            .dropDate(LocalDate.parse("2025-01-01"))
            .build()));

  }

  @Test
  void applyTrackerStatus_Finished_NoHistory() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate finishDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.FINISHED)
        .startDate(startDate)
        .finishDate(finishDate)
        .build());

    assertEquals(TrackerStatus.FINISHED, tracker.getStatus());
    assertEquals(startDate, tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertEquals(finishDate, tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(TrackerStatus.FINISHED, tracker.getHistory().get(0).getStatus());
    assertEquals(finishDate, tracker.getHistory().get(0).getDate());
    assertEquals(2, tracker.getHistory().get(0).getSequence());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());
    assertEquals(startDate, tracker.getHistory().get(1).getDate());
    assertEquals(1, tracker.getHistory().get(1).getSequence());

  }

  @Test
  void applyTrackerStatus_Finished_WithReadingEvent() {

    LocalDate originalStartDate = LocalDate.parse("2025-01-01");
    LocalDate newStartDate = LocalDate.parse("2025-01-02");
    LocalDate finishDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.READING)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.READING, originalStartDate, 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.FINISHED)
        .startDate(newStartDate)
        .finishDate(finishDate)
        .build());

    assertEquals(TrackerStatus.FINISHED, tracker.getStatus());
    assertEquals(newStartDate, tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertEquals(finishDate, tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(TrackerStatus.FINISHED, tracker.getHistory().get(0).getStatus());
    assertEquals(finishDate, tracker.getHistory().get(0).getDate());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());
    assertEquals(newStartDate, tracker.getHistory().get(1).getDate());

  }

  @Test
  void applyTrackerStatus_Finished_WithNonReadingEvent() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate finishDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.WANT_TO_READ)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.WANT_TO_READ, LocalDate.parse("2024-12-31"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.FINISHED)
        .startDate(startDate)
        .finishDate(finishDate)
        .build());

    assertEquals(TrackerStatus.FINISHED, tracker.getStatus());
    assertEquals(3, tracker.getHistory().size());
    assertEquals(TrackerStatus.FINISHED, tracker.getHistory().get(0).getStatus());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());
    assertEquals(TrackerStatus.WANT_TO_READ, tracker.getHistory().get(2).getStatus());

  }

  @Test
  void applyTrackerStatus_Finished_WithMatchingHistory() {

    LocalDate originalStartDate = LocalDate.parse("2025-01-01");
    LocalDate originalFinishDate = LocalDate.parse("2025-01-05");
    LocalDate newStartDate = LocalDate.parse("2025-01-02");
    LocalDate newFinishDate = LocalDate.parse("2025-01-06");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.FINISHED)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.FINISHED, originalFinishDate, 2),
            createEvent(TrackerStatus.READING, originalStartDate, 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.FINISHED)
        .startDate(newStartDate)
        .finishDate(newFinishDate)
        .build());

    assertEquals(TrackerStatus.FINISHED, tracker.getStatus());
    assertEquals(newStartDate, tracker.getStartDate());
    assertNull(tracker.getDropDate());
    assertEquals(newFinishDate, tracker.getFinishDate());

    assertEquals(2, tracker.getHistory().size());
    assertEquals(newFinishDate, tracker.getHistory().get(0).getDate());
    assertEquals(newStartDate, tracker.getHistory().get(1).getDate());

  }

  @Test
  void applyTrackerStatus_Finished_WithMatchingHistoryAndSameDates() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate finishDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.FINISHED)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.FINISHED, finishDate, 2),
            createEvent(TrackerStatus.READING, startDate, 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.FINISHED)
        .startDate(startDate)
        .finishDate(finishDate)
        .build());

    assertEquals(TrackerStatus.FINISHED, tracker.getStatus());
    assertEquals(2, tracker.getHistory().size());
    assertEquals(finishDate, tracker.getHistory().get(0).getDate());
    assertEquals(startDate, tracker.getHistory().get(1).getDate());

  }

  @Test
  void applyTrackerStatus_Finished_WithNonMatchingHistory() {

    LocalDate startDate = LocalDate.parse("2025-01-01");
    LocalDate finishDate = LocalDate.parse("2025-01-05");

    Tracker tracker = Tracker.builder()
        .status(TrackerStatus.DROPPED)
        .history(new ArrayList<>(List.of(
            createEvent(TrackerStatus.DROPPED, LocalDate.parse("2025-01-03"), 2),
            createEvent(TrackerStatus.WANT_TO_READ, LocalDate.parse("2024-12-31"), 1)
        )))
        .build();

    tracker.applyTrackerStatus(TrackerStatusCommand.builder()
        .status(TrackerStatus.FINISHED)
        .startDate(startDate)
        .finishDate(finishDate)
        .build());

    assertEquals(TrackerStatus.FINISHED, tracker.getStatus());
    assertEquals(4, tracker.getHistory().size());
    assertEquals(TrackerStatus.FINISHED, tracker.getHistory().get(0).getStatus());
    assertEquals(TrackerStatus.READING, tracker.getHistory().get(1).getStatus());

  }

  @Test
  void applyTrackerStatus_Finished_InvalidDate() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    assertThrows(InvalidTrackerDatesException.class,
        () -> tracker.applyTrackerStatus(TrackerStatusCommand.builder()
            .status(TrackerStatus.FINISHED)
            .startDate(LocalDate.parse("2025-01-05"))
            .finishDate(LocalDate.parse("2025-01-01"))
            .build()));

  }

  @Test
  void applyTrackerStatus_Finished_SameDateInvalid() {

    Tracker tracker = Tracker.builder()
        .history(new ArrayList<>())
        .build();

    assertThrows(InvalidTrackerDatesException.class,
        () -> tracker.applyTrackerStatus(TrackerStatusCommand.builder()
            .status(TrackerStatus.FINISHED)
            .startDate(LocalDate.parse("2025-01-01"))
            .finishDate(LocalDate.parse("2025-01-01"))
            .build()));

  }

  private static TrackerStatusEvent createEvent(TrackerStatus status, LocalDate date, int sequence) {

    return TrackerStatusEvent.builder()
        .status(status)
        .date(date)
        .sequence(sequence)
        .build();

  }

}