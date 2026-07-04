package com.kyra.catalogsrv.presentation.rest;

import com.kyra.catalogsrv.configuration.security.UserPermissions;
import com.kyra.catalogsrv.core.application.services.tracking.TrackingService;
import com.kyra.catalogsrv.core.application.services.tracking.TrackingStatsService;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.common.PageResultDto;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.MyTrackersSearchDto;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.TrackerDto;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.TrackerOptionsDto;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.TrackerStatsDto;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.TrackerSummaryDto;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.TrackingMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.security.Principal;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tracking")
@AllArgsConstructor
@Validated
public class TrackingController {

  private TrackingService trackingService;

  private TrackingStatsService trackingStatsService;

  private TrackingMapper trackingMapper;

  private CommonMapper commonMapper;

  @GetMapping("/options")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("isAuthenticated()")
  public TrackerOptionsDto getOptions() {
    return new TrackerOptionsDto(
        trackingService.getBookFormats(),
        trackingMapper.toBookReactionDtos(trackingService.getBookReactions()),
        trackingService.getTrackerStatuses());
  }

  @PostMapping("/my-trackers")
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public TrackerDto addTracker(@Valid @RequestBody TrackerDto trackerDto, Principal principal)
      throws DuplicatedInstancePropertyException {

    String username = principal.getName();

    return trackingMapper.toTrackerDto(
        trackingService.addTracker(username, trackingMapper.toTracker(trackerDto)));

  }

  @PutMapping("/my-trackers/{trackerId}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public TrackerDto updateTracker(
      @PathVariable Integer trackerId,
      @Valid @RequestBody TrackerDto trackerDto,
      Principal principal
  ) throws InstanceNotFoundException, InstancePropertyException {

    String username = principal.getName();
    trackerDto.setId(trackerId);

    return trackingMapper.toTrackerDto(
        trackingService.updateTracker(username, trackingMapper.toTracker(trackerDto)));

  }

  @DeleteMapping("/my-trackers/{trackerId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public void discardTracker(@PathVariable Integer trackerId, Principal principal)
      throws InstanceNotFoundException {

    String username = principal.getName();
    trackingService.discardTracker(username, trackerId);

  }

  @GetMapping("/my-trackers/{trackerId}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public TrackerDto getTracker(@PathVariable Integer trackerId, Principal principal)
      throws InstanceNotFoundException {

    String username = principal.getName();
    return trackingMapper.toTrackerDto(trackingService.getTracker(username, trackerId));

  }

  @GetMapping("/my-trackers/by-book/{bookId}/status")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public String getTrackerStatusByBook(@PathVariable String bookId, Principal principal)
      throws InstancePropertyNotFoundException {

    String username = principal.getName();
    return trackingService.getBookTrackerStatus(username, bookId).name();

  }

  @GetMapping("/my-trackers/by-book/{bookId}")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public TrackerDto getTrackerByBook(@PathVariable String bookId, Principal principal)
      throws InstancePropertyNotFoundException {

    String username = principal.getName();
    return trackingMapper.toTrackerDto(trackingService.getTrackerByBook(username, bookId));

  }

  @PostMapping("/my-trackers/search")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public PageResultDto<TrackerSummaryDto> getTracker(
      @Valid @RequestBody MyTrackersSearchDto searchDto,
      Principal principal) {

    String username = principal.getName();

    return trackingMapper.toTrackerSummaryDtos(
        trackingService.searchTrackers(username,
            TrackerStatus.valueOf(searchDto.getStatus()),
            commonMapper.toPageRequest(searchDto.getPageRequest()))
    );

  }

  @GetMapping("/my-trackers/stats")
  @ResponseStatus(HttpStatus.OK)
  @PreAuthorize("hasAuthority('" + UserPermissions.MANAGE_MY_TRACKERS + "')")
  public TrackerStatsDto getMyTrackerStats(
      @Positive @RequestParam(defaultValue = "12") int monthsBack,
      Principal principal) {

    String username = principal.getName();

    return trackingMapper.toTrackerStatsDto(
        trackingStatsService.getUserTrackingStats(username, monthsBack));

  }

}
