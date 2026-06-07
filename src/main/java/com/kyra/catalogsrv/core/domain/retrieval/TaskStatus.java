package com.kyra.catalogsrv.core.domain.retrieval;

import java.util.List;

public enum TaskStatus {

  CANCELED,
  COMPLETED,
  FAILED,
  IN_PROGRESS,
  REGISTERED;

  public static List<TaskStatus> pendingStatus() {
    return List.of(
        REGISTERED,
        IN_PROGRESS);
  }

  public static List<TaskStatus> finishedStatus() {
    return List.of(
        COMPLETED,
        FAILED,
        CANCELED);
  }

  public boolean isFinished() {
    return finishedStatus().contains(this);
  }

}
