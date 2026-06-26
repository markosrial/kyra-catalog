package com.kyra.catalogsrv.core.application.services.tracking;

import com.kyra.catalogsrv.core.domain.tracking.TrackerStats;

public interface TrackingStatsService {

  TrackerStats getUserTrackingStats(String username, int monthsBack);
}
