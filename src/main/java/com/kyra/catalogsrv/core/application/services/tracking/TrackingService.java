package com.kyra.catalogsrv.core.application.services.tracking;

import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.UnmodifiableInstancePropertyException;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface TrackingService {

  List<String> getBookFormats();

  List<BookReaction> getBookReactions();

  List<String> getTrackerStatuses();

  TrackerStatus getBookTrackerStatus(String username, String bookId)
      throws InstancePropertyNotFoundException;

  Tracker addTracker(String username, Tracker tracker)
      throws DuplicatedInstancePropertyException;

  Tracker updateTracker(String username, Tracker trackerUpdate)
      throws InstanceNotFoundException, InstancePropertyException;

  void discardTracker(String username, Integer trackerId) throws InstanceNotFoundException;

  Tracker getTracker(String username, Integer trackerId) throws InstanceNotFoundException;

  Tracker getTrackerByBook(String username, String bookId) throws InstancePropertyNotFoundException;

  PageResult<Tracker> searchTrackers(String username, TrackerStatus status,
      PageRequest pageOptions);

}
