package com.kyra.catalogsrv.core.application.services.tracking;

import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.UnmodifiableInstancePropertyException;
import com.kyra.catalogsrv.core.domain.tracking.BookFormat;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerSort;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatusCommand;
import com.kyra.catalogsrv.i18n.I18NEntityConstants;
import com.kyra.catalogsrv.i18n.I18NPropertyConstants;
import com.kyra.catalogsrv.infrastructure.repositories.jpa.TrackersRepository;
import java.util.Arrays;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class TrackingServiceImpl implements TrackingService {

  private TrackersRepository trackersRepository;

  @Override
  public List<String> getBookFormats() {
    return Arrays.stream(BookFormat.values()).map(Enum::name).sorted().toList();
  }

  @Override
  public List<BookReaction> getBookReactions() {
    return Arrays.stream(BookReaction.values()).sorted().toList();
  }

  @Override
  public List<String> getTrackerStatuses() {
    return Arrays.stream(TrackerStatus.values()).map(Enum::name).sorted().toList();
  }

  @Override
  public TrackerStatus getBookTrackerStatus(String username, String bookId)
      throws InstancePropertyNotFoundException {

    return trackersRepository.findStatusByBookIdAndUsername(bookId, username)
        .orElseThrow(() -> new InstancePropertyNotFoundException(I18NEntityConstants.TRACKER,
            I18NPropertyConstants.BOOK_ID, bookId));

  }

  @Transactional
  @Override
  public Tracker addTracker(String username, Tracker tracker)
      throws DuplicatedInstancePropertyException {

    if (trackersRepository.existsByBookIdAndUsername(tracker.getBookId(), username)) {
      throw new DuplicatedInstancePropertyException(I18NEntityConstants.TRACKER,
          I18NPropertyConstants.BOOK_ID, tracker.getBookId());
    }

    Tracker newTracker = Tracker.builder()
        .username(username)
        .bookId(tracker.getBookId())
        .bookTitle(tracker.getBookTitle())
        .format(tracker.getFormat())
        .rating(tracker.getRating())
        .criteriaRatings(tracker.getCriteriaRatings())
        .reaction(tracker.getReaction())
        .favouriteCharacter(tracker.getFavouriteCharacter())
        .favouriteShip(tracker.getFavouriteShip())
        .favouriteChapters(tracker.getFavouriteChapters())
        .build();

    // Apply status change
    TrackerStatusCommand statusCommand = TrackerStatusCommand.builder()
        .status(tracker.getStatus())
        .startDate(tracker.getStartDate())
        .dropDate(tracker.getDropDate())
        .finishDate(tracker.getFinishDate())
        .build();
    newTracker.applyTrackerStatus(statusCommand);

    return trackersRepository.save(newTracker);

  }

  @Transactional
  @Override
  public Tracker updateTracker(String username, Tracker trackerUpdate)
      throws InstanceNotFoundException, InstancePropertyException {

    Tracker tracker = this.getTracker(username, trackerUpdate.getId());

    if (!tracker.getBookId().equals(trackerUpdate.getBookId())) {
      throw new UnmodifiableInstancePropertyException(I18NEntityConstants.TRACKER, I18NPropertyConstants.BOOK_ID, tracker.getBookId(), trackerUpdate.getBookId());
    }

    // Update if book title present - Useful when book title was changed
    if (trackerUpdate.getBookTitle() != null) {
      tracker.setBookTitle(trackerUpdate.getBookTitle());
    }

    tracker.setStatus(trackerUpdate.getStatus());
    tracker.setFormat(trackerUpdate.getFormat());
    tracker.setRating(trackerUpdate.getRating());
    tracker.setCriteriaRatings(trackerUpdate.getCriteriaRatings());
    tracker.setReaction(trackerUpdate.getReaction());
    tracker.setFavouriteCharacter(trackerUpdate.getFavouriteCharacter());
    tracker.setFavouriteShip(trackerUpdate.getFavouriteShip());
    tracker.setFavouriteChapters(trackerUpdate.getFavouriteChapters());

    // Apply status change
    TrackerStatusCommand statusCommand = TrackerStatusCommand.builder()
        .status(trackerUpdate.getStatus())
        .startDate(trackerUpdate.getStartDate())
        .dropDate(trackerUpdate.getDropDate())
        .finishDate(trackerUpdate.getFinishDate())
        .build();
    tracker.applyTrackerStatus(statusCommand);

    return tracker;

  }

  @Transactional
  @Override
  public void discardTracker(String username, Integer trackerId) throws InstanceNotFoundException {

    // Validate it exists for the user
    checkUserTracker(username, trackerId);

    trackersRepository.deleteById(trackerId);

  }

  @Transactional(readOnly = true)
  @Override
  public Tracker getTracker(String username, Integer trackerId) throws InstanceNotFoundException {

    Tracker tracker = trackersRepository.findByIdAndUsername(trackerId, username)
        .orElseThrow(() -> new InstanceNotFoundException(I18NEntityConstants.TRACKER, trackerId));

    // Force loading lazy collections
    tracker.getFavouriteChapters().size();

    return tracker;
  }

  @Transactional(readOnly = true)
  @Override
  public Tracker getTrackerByBook(String username, String bookId)
      throws InstancePropertyNotFoundException {

    Tracker tracker = trackersRepository.findByBookIdAndUsername(bookId, username)
        .orElseThrow(() -> new InstancePropertyNotFoundException(I18NEntityConstants.TRACKER,
            I18NPropertyConstants.BOOK_ID, bookId));

    // Force loading lazy collections
    tracker.getFavouriteChapters().size();

    return tracker;
  }

  @Transactional(readOnly = true)
  @Override
  public PageResult<Tracker> searchTrackers(String username, TrackerStatus status,
      PageRequest pageOptions) {

    return PageResult.fromPage(
        trackersRepository.getTrackerByUsernameAndStatus(username, status,
            pageOptions.withSort(Direction.DESC, TrackerSort.LAST_MODIFICATION.getPropertyName())));

  }

  private void checkUserTracker(String username, Integer trackerId)
      throws InstanceNotFoundException {

    if (!trackersRepository.existsByIdAndUsername(trackerId, username)) {
      throw new InstanceNotFoundException(I18NEntityConstants.TRACKER, trackerId);
    }

  }

}
