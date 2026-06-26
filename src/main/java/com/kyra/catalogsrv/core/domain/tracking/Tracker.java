package com.kyra.catalogsrv.core.domain.tracking;

import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerCommandException;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerDatesException;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.TrackerStatusException;
import com.kyra.catalogsrv.i18n.I18NPropertyConstants;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "trackers")
@EntityListeners(AuditingEntityListener.class)
public class Tracker {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "book_id", nullable = false, length = 50)
  private String bookId;

  @Column(name = "book_title", nullable = false, length = 200)
  private String bookTitle;

  @Column(name = "username", nullable = false, length = 50)
  private String username;

  @Enumerated(EnumType.STRING)
  @Column(name = "book_format", nullable = false)
  private BookFormat format;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private TrackerStatus status;

  @Column(name = "rating")
  private Integer rating;

  @Embedded
  @Builder.Default
  private CriteriaRatings criteriaRatings = new CriteriaRatings();

  @Enumerated(EnumType.STRING)
  @Column(name = "reaction")
  private BookReaction reaction;

  @Column(name = "fav_character", length = 50)
  private String favouriteCharacter;

  @Embedded
  @Builder.Default
  private CharacterRelationship favouriteShip = new CharacterRelationship();

  @ElementCollection
  @CollectionTable(
      name = "fav_chapters",
      joinColumns = @JoinColumn(name = "tracker_id")
  )
  @Column(name = "chapter")
  @Builder.Default
  private List<String> favouriteChapters = new ArrayList<>();

  @Column(name = "start_date")
  private LocalDate startDate;

  @Column(name = "finish_date")
  private LocalDate finishDate;

  @Column(name = "drop_date")
  private LocalDate dropDate;

  @OneToMany(
      mappedBy = "tracker",
      cascade = CascadeType.ALL,
      orphanRemoval = true
  )
  @OrderBy("sequence DESC")
  @Builder.Default
  private List<TrackerStatusEvent> history = new ArrayList<>();

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private OffsetDateTime created;

  @LastModifiedDate
  @Column(nullable = false)
  private OffsetDateTime modified;

  @Transient
  private Integer nextHistorySequence;

  public void applyTrackerStatus(TrackerStatusCommand command) throws TrackerStatusException {

    if (command == null || command.getStatus() == null) {
      throw new InvalidTrackerCommandException();
    }

    switch (command.getStatus()) {
      case WANT_TO_READ:
        applyWantToRead(this);
        break;
      case READING:
        applyReading(this, command);
        break;
      case DROPPED:
        applyDrop(this, command);
        break;
      case FINISHED:
        applyFinish(this, command);
        break;
    }

  }

  private void addEvent(TrackerStatus status, LocalDate date) {

    if (date == null) {
      throw new NullPointerException();
    }

    if (history == null) {
      history = new ArrayList<>();
    }

    if (this.nextHistorySequence == null) {
      this.nextHistorySequence = history.stream()
          .mapToInt(TrackerStatusEvent::getSequence)
          .max()
          .orElse(0);
    }

    history.add(0,
        TrackerStatusEvent.builder()
            .tracker(this)
            .status(status)
            .date(date)
            .sequence(++this.nextHistorySequence)
            .build()
    );
  }

  private void applyWantToRead(Tracker tracker) {

    LocalDate date = LocalDate.now();

    // No previous history
    if (tracker.getStatus() == null || tracker.getHistory() == null
        || tracker.getHistory().isEmpty()) {
      tracker.addEvent(TrackerStatus.WANT_TO_READ, date);
    }

    // Last event is not WantToRead
    if (TrackerStatus.WANT_TO_READ != tracker.getHistory().get(0).getStatus()) {
      tracker.addEvent(TrackerStatus.WANT_TO_READ, date);
    }

    // Set new status and clean derived dates
    tracker.setStatus(TrackerStatus.WANT_TO_READ);
    tracker.setStartDate(null);
    tracker.setDropDate(null);
    tracker.setFinishDate(null);

  }

  private void applyReading(Tracker tracker, TrackerStatusCommand command) {

    // No previous history
    if (tracker.getStatus() == null || tracker.getHistory() == null
        || tracker.getHistory().isEmpty()) {
      tracker.addEvent(TrackerStatus.READING, command.getStartDate());
    } else {

      // Last event validations
      TrackerStatusEvent lastEvent = tracker.getHistory().get(0);
      if (TrackerStatus.READING != lastEvent.getStatus()) {
        tracker.addEvent(TrackerStatus.READING, command.getStartDate());
      }
      // Check if last event matches status but with different date - then update that value
      else if (!command.getStartDate().equals(lastEvent.getDate())) {
        lastEvent.setDate(command.getStartDate());
      }

    }

    // Set new status and derived dates
    tracker.setStatus(TrackerStatus.READING);
    tracker.setStartDate(command.getStartDate());
    tracker.setDropDate(null);
    tracker.setFinishDate(null);
  }

  private void applyDrop(Tracker tracker, TrackerStatusCommand command) {

    // Validate dates order
    if (!command.getDropDate().isAfter(command.getStartDate())) {
      throw new InvalidTrackerDatesException(
          I18NPropertyConstants.START_DATE, command.getStartDate(),
          I18NPropertyConstants.DROP_DATE, command.getDropDate()
      );
    }

    // No previous history or just 1 event - we need to add READING and DROP to the history
    if (tracker.getStatus() == null || tracker.getHistory() == null
        || tracker.getHistory().size() < 2) {

      tracker.getHistory().stream().findFirst()
          .filter(h -> TrackerStatus.READING.equals(h.getStatus()))
          .ifPresentOrElse(
              // Update READING date
              te -> te.setDate(command.getStartDate()),
              // Otherwise add READING event
              () -> tracker.addEvent(TrackerStatus.READING, command.getStartDate())
          );
      tracker.addEvent(TrackerStatus.DROPPED, command.getDropDate());

    } else {

      // Last event validations
      TrackerStatusEvent lastEvent = tracker.getHistory().get(0);
      TrackerStatusEvent prevEvent = tracker.getHistory().get(1);

      // Events match the correct historic state READING > DROPPED
      if (TrackerStatus.DROPPED.equals(lastEvent.getStatus())
          && TrackerStatus.READING.equals(prevEvent.getStatus())) {

        // Check if dates have changed and update if needed
        if (!command.getDropDate().equals(lastEvent.getDate())) {
          lastEvent.setDate(command.getDropDate());
        }

        if (!command.getStartDate().equals(prevEvent.getDate())) {
          prevEvent.setDate(command.getStartDate());
        }
      }
      // When event order doesn't match just add as new registries to the historic
      else {

        tracker.addEvent(TrackerStatus.READING, command.getStartDate());
        tracker.addEvent(TrackerStatus.DROPPED, command.getDropDate());

      }
    }

    // Set new status and derived dates
    tracker.setStatus(TrackerStatus.DROPPED);
    tracker.setStartDate(command.getStartDate());
    tracker.setDropDate(command.getDropDate());
    tracker.setFinishDate(null);

  }

  private void applyFinish(Tracker tracker, TrackerStatusCommand command) {

    // Validate dates order
    if (!command.getFinishDate().isAfter(command.getStartDate())) {
      throw new InvalidTrackerDatesException(
          I18NPropertyConstants.START_DATE, command.getStartDate(),
          I18NPropertyConstants.FINISH_DATE, command.getFinishDate()
      );
    }

    // No previous history or just 1 event - we need to add READING and DROP to the history
    if (tracker.getStatus() == null || tracker.getHistory() == null
        || tracker.getHistory().size() < 2) {

      tracker.getHistory().stream().findFirst()
          .filter(h -> TrackerStatus.READING.equals(h.getStatus()))
          .ifPresentOrElse(
              // Update READING date
              te -> te.setDate(command.getStartDate()),
              // Otherwise add READING event
              () -> tracker.addEvent(TrackerStatus.READING, command.getStartDate())
          );
      tracker.addEvent(TrackerStatus.FINISHED, command.getFinishDate());

    } else {

      // Last event validations
      TrackerStatusEvent lastEvent = tracker.getHistory().get(0);
      TrackerStatusEvent prevEvent = tracker.getHistory().get(1);

      // Events match the correct historic state READING > DROPPED
      if (TrackerStatus.FINISHED.equals(lastEvent.getStatus())
          && TrackerStatus.READING.equals(prevEvent.getStatus())) {

        // Check if dates have changed and update if needed
        if (!command.getFinishDate().equals(lastEvent.getDate())) {
          lastEvent.setDate(command.getFinishDate());
        }

        if (!command.getStartDate().equals(prevEvent.getDate())) {
          prevEvent.setDate(command.getStartDate());
        }
      }
      // When event order doesn't match just add as new registries to the historic
      else {

        tracker.addEvent(TrackerStatus.READING, command.getStartDate());
        tracker.addEvent(TrackerStatus.FINISHED, command.getFinishDate());

      }
    }

    // Set new status and derived dates
    tracker.setStatus(TrackerStatus.FINISHED);
    tracker.setStartDate(command.getStartDate());
    tracker.setDropDate(null);
    tracker.setFinishDate(command.getFinishDate());

  }


}
