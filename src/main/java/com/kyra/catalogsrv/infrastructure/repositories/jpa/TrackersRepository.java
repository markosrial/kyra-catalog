package com.kyra.catalogsrv.infrastructure.repositories.jpa;

import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.core.domain.tracking.projections.TrackerStatusAggregation;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrackersRepository extends JpaRepository<Tracker, Integer> {

  /**
   * Find tracker by id and username. Loads the favourite chapters and history eagerly.
   *
   * @param id       the tracker id
   * @param username the owner user of the tracker
   * @return the tracker with all the details
   */
  @EntityGraph(attributePaths = "history")
  Optional<Tracker> findByIdAndUsername(Integer id, String username);

  @EntityGraph(attributePaths = "history")
  Optional<Tracker> findByBookIdAndUsername(String bookId, String username);

  boolean existsByIdAndUsername(Integer id, String username);

  boolean existsByBookIdAndUsername(String bookId, String username);

  @Query("""
      select t.status
      from Tracker t
      where t.bookId = :bookId
        and t.username = :username
      """)
  Optional<TrackerStatus> findStatusByBookIdAndUsername(String bookId, String username);

  Page<Tracker> getTrackerByUsernameAndStatus(String username, TrackerStatus status,
      Pageable pageable);

  @Query(value = """
      SELECT lastEv.status as status, COUNT(*) as total
      FROM (
          SELECT
              t.id,
              h.status,
              h.date,
              h.sequence,
              ROW_NUMBER() OVER (
                  PARTITION BY t.id
                  ORDER BY h.sequence DESC
              ) AS rn
          FROM trackers t
          INNER JOIN tracker_status_event h
              ON h.tracker_id = t.id
          WHERE t.username = :username
      ) lastEv
      WHERE lastEv.rn = 1
        AND lastEv.date > :fromDate
      GROUP BY lastEv.status
      """, nativeQuery = true)
  List<TrackerStatusAggregation> countTrackerStatusByUsername(String username, LocalDate fromDate);

  @Query(value = """
      SELECT lastEv.book_id
      FROM (
          SELECT
              t.id,
              t.book_id,
              h.date,
              h.sequence,
              ROW_NUMBER() OVER (
                  PARTITION BY t.id
                  ORDER BY h.sequence DESC
              ) AS rn
          FROM trackers t
          INNER JOIN tracker_status_event h
              ON h.tracker_id = t.id
          WHERE t.username = :username
              AND t.status IN ('READING', 'FINISHED')
      ) lastEv
      WHERE lastEv.rn = 1
        AND lastEv.date > :fromDate
      GROUP BY lastEv.book_id
      """, nativeQuery = true)
  List<String> getRecentActiveBooksByUsername(@Param("username") String username,
      @Param("fromDate") LocalDate fromDate);

}
