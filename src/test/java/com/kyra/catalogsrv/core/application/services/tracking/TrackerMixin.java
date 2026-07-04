package com.kyra.catalogsrv.core.application.services.tracking;

import com.kyra.catalogsrv.core.domain.tracking.BookFormat;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.CharacterRelationship;
import com.kyra.catalogsrv.core.domain.tracking.CriteriaRatings;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import java.util.List;

public class TrackerMixin {


  public static Tracker createTrackerSample(String bookId, String bookTitle,
      TrackerStatus status) {

    return Tracker.builder()
        .bookId(bookId)
        .bookTitle(bookTitle)
        .format(BookFormat.EBOOK)
        .status(status)
        .rating(4)
        .criteriaRatings(new CriteriaRatings(5, 4, 3))
        .reaction(BookReaction.HAPPY)
        .favouriteCharacter("Character 1")
        .favouriteShip(new CharacterRelationship(
            "Character A", "Character B"
        ))
        .favouriteChapters(List.of("Chapter 1", "Chapter 2"))
        .build();

  }

}
