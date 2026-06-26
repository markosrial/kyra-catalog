package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.CharacterRelationship;
import com.kyra.catalogsrv.core.domain.tracking.CriteriaRatings;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStats;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageResultDto;
import java.util.List;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CommonMapper.class})
public interface TrackingMapper {

  @Mapping(target = "name", expression = "java(bookReaction.name())")
  BookReactionDto toBookReactionDto(BookReaction bookReaction);

  List<BookReactionDto> toBookReactionDtos(List<BookReaction> reactions);

  TrackerDto toTrackerDto(Tracker tracker);

  Tracker toTracker(TrackerDto trackerDto);

  TrackerSummaryDto toTrackerSummaryDto(Tracker tracker);

  PageResultDto<TrackerSummaryDto> toTrackerSummaryDtos(PageResult<Tracker> books);

  TrackerStatsDto toTrackerStatsDto(TrackerStats stats);

  @Condition
  default boolean isNotEmpty(CriteriaRatings ratings) {
    return ratings != null && (ratings.getEnding() != null || ratings.getPlot() != null
        || ratings.getLove() != null);
  }

  @Condition
  default boolean isNotEmpty(CharacterRelationship charShip) {
    return charShip != null && (charShip.getCharacterA() != null
        || charShip.getCharacterB() != null);
  }

}
