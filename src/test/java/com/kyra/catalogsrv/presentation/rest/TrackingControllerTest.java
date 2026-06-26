package com.kyra.catalogsrv.presentation.rest;

import static com.kyra.catalogsrv.presentation.rest.AuthorizationMixin.ADMIN;
import static com.kyra.catalogsrv.presentation.rest.AuthorizationMixin.USER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kyra.catalogsrv.configuration.MessageConfiguration;
import com.kyra.catalogsrv.configuration.security.NoOpSecurityConfig;
import com.kyra.catalogsrv.core.application.services.tracking.TrackingService;
import com.kyra.catalogsrv.core.application.services.tracking.TrackingStatsService;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.UnmodifiableInstancePropertyException;
import com.kyra.catalogsrv.core.domain.tracking.BookFormat;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.CharacterRelationship;
import com.kyra.catalogsrv.core.domain.tracking.CriteriaRatings;
import com.kyra.catalogsrv.core.domain.tracking.Tracker;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStats;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatusEvent;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerCommandException;
import com.kyra.catalogsrv.core.domain.tracking.exceptions.InvalidTrackerDatesException;
import com.kyra.catalogsrv.i18n.I18NEntityConstants;
import com.kyra.catalogsrv.i18n.I18NPropertyConstants;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapperImpl;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorMapper;
import com.kyra.catalogsrv.presentation.rest.dtos.tracking.TrackingMapperImpl;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TrackingController.class)
@Import({
    TrackingMapperImpl.class,
    CommonMapperImpl.class,
    ErrorMapper.class,
    NoOpSecurityConfig.class,
    MessageConfiguration.class
})
@ActiveProfiles("test")
class TrackingControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private TrackingService trackingService;

  @MockitoBean
  private TrackingStatsService trackingStatsService;

  @Test
  void getOptions_Ok() throws Exception {

    when(trackingService.getBookFormats())
        .thenReturn(List.of("AUDIOBOOK", "EBOOK", "PRINTED"));
    when(trackingService.getBookReactions())
        .thenReturn(List.of(BookReaction.CRYING, BookReaction.HAPPY));
    when(trackingService.getTrackerStatuses())
        .thenReturn(List.of("DROPPED", "FINISHED", "READING", "WANT_TO_READ"));

    mockMvc.perform(get("/api/v1/tracking/options")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "formats":[
                  "AUDIOBOOK",
                  "EBOOK",
                  "PRINTED"
               ],
               "reactions":[
                  {
                     "name":"CRYING",
                     "emoji":"\\uD83D\\uDE2D"
                  },
                  {
                     "name":"HAPPY",
                     "emoji":"\\uD83D\\uDE0A"
                  }
               ],
               "statuses":[
                  "DROPPED",
                  "FINISHED",
                  "READING",
                  "WANT_TO_READ"
               ]
            }
            """));

    mockMvc.perform(get("/api/v1/tracking/options")
            .with(ADMIN))
        .andExpect(status().isOk());

  }

  @Test
  void getOptions_Unauthorized() throws Exception {

    mockMvc.perform(get("/api/v1/tracking/options")
            .with(httpBasic("unknown", "unknown")))
        .andExpect(status().isUnauthorized());

  }

  @Test
  void addTracker_Ok() throws Exception {

    Tracker tracker = createTrackerSample(1, "book-1", "Book 1");
    // Additional data for the tracker
    tracker.setStatus(TrackerStatus.FINISHED);
    tracker.setStartDate(LocalDate.parse("2025-01-01"));
    tracker.setFinishDate(LocalDate.parse("2025-01-02"));
    tracker.setHistory(List.of(
        TrackerStatusEvent.builder()
            .id(1)
            .status(TrackerStatus.READING)
            .date(LocalDate.parse("2025-01-01"))
            .sequence(1)
            .build(),
        TrackerStatusEvent.builder()
            .id(2)
            .status(TrackerStatus.FINISHED)
            .date(LocalDate.parse("2025-01-02"))
            .sequence(2)
            .build()
    ));

    when(trackingService.addTracker(eq("user"), any(Tracker.class)))
        .thenReturn(tracker);

    mockMvc.perform(post("/api/v1/tracking/my-trackers")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1",
                   "format":"EBOOK",
                   "status":"READING",
                   "startDate":"2025-01-01",
                   "finishDate":"2025-01-02",
                   "rating":4,
                   "criteriaRatings":{
                      "love":3,
                      "plot":5,
                      "ending":4
                   },
                   "reaction":"HAPPY",
                   "favouriteCharacter":"Character 1",
                   "favouriteShip":{
                      "characterA":"Character A",
                      "characterB":"Character B"
                   },
                   "favouriteChapters":[
                      "Chapter 1",
                      "Chapter 2"
                   ]
                }
                """)
            .with(USER))
        .andExpect(status().isCreated())
        .andExpect(content().json("""
            {
               "id":1,
               "bookId":"book-1",
               "bookTitle":"Book 1",
               "format":"EBOOK",
               "status":"FINISHED",
               "rating":4,
               "criteriaRatings":{
                  "love":4,
                  "plot":3,
                  "ending":5
               },
               "reaction":"HAPPY",
               "favouriteCharacter":"Character 1",
               "favouriteShip":{
                  "characterA":"Character A",
                  "characterB":"Character B"
               },
               "favouriteChapters":[
                  "Chapter 1",
                  "Chapter 2"
               ],
               "startDate":"2025-01-01",
               "finishDate":"2025-01-02",
               "history":[
                  {
                     "status":"READING",
                     "date":"2025-01-01",
                     "sequence":1
                  },
                  {
                     "status":"FINISHED",
                     "date":"2025-01-02",
                     "sequence":2
                  }
               ],
               "created":"2025-01-01T10:00:00Z",
               "modified":"2025-01-01T10:10:00Z"
            }
            """));

    Tracker trackerMinimalData = Tracker.builder()
        .id(2)
        .bookId("book-2")
        .bookTitle("Book 2")
        .format(BookFormat.AUDIOBOOK)
        .status(TrackerStatus.WANT_TO_READ)
        .created(OffsetDateTime.parse("2025-01-01T10:00:00Z"))
        .modified(OffsetDateTime.parse("2025-01-01T10:00:00Z"))
        .build();

    when(trackingService.addTracker(eq("user"), any(Tracker.class)))
        .thenReturn(trackerMinimalData);

    mockMvc.perform(post("/api/v1/tracking/my-trackers")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-2",
                   "bookTitle":"Book 2",
                   "format":"AUDIOBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isCreated())
        .andExpect(content().json("""
            {
               "id":2,
               "bookId":"book-2",
               "bookTitle":"Book 2",
               "format":"AUDIOBOOK",
               "status":"WANT_TO_READ",
               "favouriteChapters":[
               ],
               "history":[
               ],
               "created":"2025-01-01T10:00:00Z",
               "modified":"2025-01-01T10:00:00Z"
            }
            """));

  }

  @Test
  void addTracker_BadRequest() throws Exception {

    mockMvc.perform(post("/api/v1/tracking/my-trackers")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"bookId",
                     "message":"must not be blank"
                  },
                  {
                     "field":"bookTitle",
                     "message":"must not be blank"
                  },
                  {
                     "field":"format",
                     "message":"must not be null"
                  },
                  {
                     "field":"status",
                     "message":"must not be null"
                  }
               ]
            }
            """));

    mockMvc.perform(post("/api/v1/tracking/my-trackers")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"",
                   "bookTitle":"",
                   "format":"INVALID_FORMAT",
                   "status":"INVALID_STATUS",
                   "rating":6,
                   "criteriaRatings":{
                      "love":0,
                      "plot":6,
                      "ending":0
                   },
                   "reaction":"INVALID_REACTION",
                   "favouriteCharacter":"",
                   "favouriteShip":{
                      "characterA":""
                   },
                   "favouriteChapters":[
                      "",
                      "  "
                   ]
                }
                """)
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
             {
               "fieldErrors":[
                  {
                     "field":"bookId",
                     "message":"must not be blank"
                  },
                  {
                     "field":"bookTitle",
                     "message":"must not be blank"
                  },
                  {
                     "field":"bookTitle",
                     "message":"size must be between 1 and 200"
                  },
                  {
                     "field":"format",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"status",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"reaction",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"rating",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"criteriaRatings.plot",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"criteriaRatings.ending",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"criteriaRatings.love",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"favouriteCharacter",
                     "message":"size must be between 1 and 50"
                  },
                  {
                     "field":"favouriteShip.characterA",
                     "message":"must not be blank"
                  },
                  {
                     "field":"favouriteShip.characterA",
                     "message":"size must be between 1 and 50"
                  },
                  {
                     "field":"favouriteShip.characterB",
                     "message":"must not be blank"
                  },
                  {
                     "field":"favouriteChapters[0]",
                     "message":"must not be blank"
                  },
                  {
                     "field":"favouriteChapters[1]",
                     "message":"must not be blank"
                  }
               ]
            }
            """));

  }


  @Test
  void addTracker_Conflict() throws Exception {

    when(trackingService.addTracker(eq("user"), any(Tracker.class)))
        .thenThrow(new DuplicatedInstancePropertyException(I18NEntityConstants.TRACKER,
            I18NPropertyConstants.BOOK_ID, "book-1"));

    mockMvc.perform(post("/api/v1/tracking/my-trackers")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1",
                   "format":"EBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isConflict())
        .andExpect(content().json("""
            {
               "error":"Tracker with Book ID 'book-1' already exists"
            }
            """));

  }


  @Test
  void addTracker_Forbidden() throws Exception {

    mockMvc.perform(post("/api/v1/tracking/my-trackers")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1",
                   "format":"EBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(ADMIN))
        .andExpect(status().isForbidden());

  }


  @Test
  void updateTracker_Ok() throws Exception {

    Tracker tracker = createTrackerSample(1, "book-1", "Book 1 Updated");
    tracker.setFormat(BookFormat.PRINTED);
    tracker.setStatus(TrackerStatus.DROPPED);
    tracker.setStartDate(LocalDate.parse("2025-01-01"));
    tracker.setDropDate(LocalDate.parse("2025-01-03"));
    tracker.setRating(3);
    tracker.setReaction(BookReaction.THINKING);
    tracker.setHistory(List.of(
        TrackerStatusEvent.builder()
            .id(1)
            .status(TrackerStatus.READING)
            .date(LocalDate.parse("2025-01-01"))
            .sequence(1)
            .build(),
        TrackerStatusEvent.builder()
            .id(2)
            .status(TrackerStatus.DROPPED)
            .date(LocalDate.parse("2025-01-03"))
            .sequence(2)
            .build()
    ));

    when(trackingService.updateTracker(eq("user"), any(Tracker.class)))
        .thenReturn(tracker);

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1 Updated",
                   "format":"PRINTED",
                   "status":"DROPPED",
                   "startDate":"2025-01-01",
                   "dropDate":"2025-01-03",
                   "rating":3,
                   "criteriaRatings":{
                      "love":3,
                      "plot":5,
                      "ending":4
                   },
                   "reaction":"THINKING",
                   "favouriteCharacter":"Character 1",
                   "favouriteShip":{
                      "characterA":"Character A",
                      "characterB":"Character B"
                   },
                   "favouriteChapters":[
                      "Chapter 1",
                      "Chapter 2"
                   ]
                }
                """)
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
                "id":1,
                "bookId":"book-1",
                "bookTitle":"Book 1 Updated",
                "format":"PRINTED",
                "status":"DROPPED",
                "rating":3,
                "criteriaRatings":{
                   "love":4,
                   "plot":3,
                   "ending":5
                },
                "reaction":"THINKING",
                "favouriteCharacter":"Character 1",
                "favouriteShip":{
                   "characterA":"Character A",
                   "characterB":"Character B"
                },
                "favouriteChapters":[
                   "Chapter 1",
                   "Chapter 2"
                ],
                "startDate":"2025-01-01",
                "dropDate":"2025-01-03",
                "history":[
                   {
                      "status":"READING",
                      "date":"2025-01-01",
                      "sequence":1
                   },
                   {
                      "status":"DROPPED",
                      "date":"2025-01-03",
                      "sequence":2
                   }
                ],
                "created":"2025-01-01T10:00:00Z",
                "modified":"2025-01-01T10:10:00Z"
             }
            """));

    Tracker trackerMinimalData = Tracker.builder()
        .id(2)
        .bookId("book-2")
        .bookTitle("Book 2")
        .format(BookFormat.AUDIOBOOK)
        .status(TrackerStatus.WANT_TO_READ)
        .created(OffsetDateTime.parse("2025-01-01T10:00:00Z"))
        .modified(OffsetDateTime.parse("2025-01-01T10:00:00Z"))
        .build();

    when(trackingService.updateTracker(eq("user"), any(Tracker.class)))
        .thenReturn(trackerMinimalData);

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                 {
                   "bookId":"book-2",
                   "bookTitle":"Book 2",
                   "format":"AUDIOBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "id":2,
               "bookId":"book-2",
               "bookTitle":"Book 2",
               "format":"AUDIOBOOK",
               "status":"WANT_TO_READ",
               "favouriteChapters":[],
               "history":[],
               "created":"2025-01-01T10:00:00Z",
               "modified":"2025-01-01T10:00:00Z"
            }
            """));

  }

  @Test
  void updateTracker_BadRequest() throws Exception {

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"bookId",
                     "message":"must not be blank"
                  },
                  {
                     "field":"bookTitle",
                     "message":"must not be blank"
                  },
                  {
                     "field":"format",
                     "message":"must not be null"
                  },
                  {
                     "field":"status",
                     "message":"must not be null"
                  }
               ]
            }
            """));

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                  {
                     "bookId":"",
                     "bookTitle":"",
                     "format":"INVALID_FORMAT",
                     "status":"INVALID_STATUS",
                     "rating":6,
                     "criteriaRatings":{
                        "love":0,
                        "plot":6,
                        "ending":0
                     },
                     "reaction":"INVALID_REACTION",
                     "favouriteCharacter":"",
                     "favouriteShip":{
                        "characterA":""
                     },
                     "favouriteChapters":[
                        "",
                        "  "
                     ]
                  }
                """)
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"bookId",
                     "message":"must not be blank"
                  },
                  {
                     "field":"bookTitle",
                     "message":"must not be blank"
                  },
                  {
                     "field":"bookTitle",
                     "message":"size must be between 1 and 200"
                  },
                  {
                     "field":"format",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"status",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"reaction",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"rating",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"criteriaRatings.plot",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"criteriaRatings.ending",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"criteriaRatings.love",
                     "message":"must be between 1 and 5"
                  },
                  {
                     "field":"favouriteCharacter",
                     "message":"size must be between 1 and 50"
                  },
                  {
                     "field":"favouriteShip.characterA",
                     "message":"must not be blank"
                  },
                  {
                     "field":"favouriteShip.characterA",
                     "message":"size must be between 1 and 50"
                  },
                  {
                     "field":"favouriteShip.characterB",
                     "message":"must not be blank"
                  },
                  {
                     "field":"favouriteChapters[0]",
                     "message":"must not be blank"
                  },
                  {
                     "field":"favouriteChapters[1]",
                     "message":"must not be blank"
                  }
               ]
            }
            """));

  }

  @Test
  void updateTracker_NotFound() throws Exception {

    when(trackingService.updateTracker(eq("user"), any(Tracker.class)))
        .thenThrow(new InstanceNotFoundException(I18NEntityConstants.TRACKER, 1));

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1",
                   "format":"EBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
               "error":"No Tracker found with key '1'"
            }
            """));

  }

  @Test
  void updateTracker_TrackerStatusErrors() throws Exception {

    when(trackingService.updateTracker(eq("user"), any(Tracker.class)))
        .thenThrow(new InvalidTrackerCommandException());

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1",
                   "format":"EBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "error":"Invalid tracker command change"
            }
            """));

    when(trackingService.updateTracker(eq("user"), any(Tracker.class)))
        .thenThrow(new InvalidTrackerDatesException(I18NPropertyConstants.START_DATE, LocalDate.parse("2025-10-01"),
            I18NPropertyConstants.DROP_DATE, LocalDate.parse("2025-09-15")));

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-1",
                   "bookTitle":"Book 1",
                   "format":"EBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "error":"Invalid status dates: Start date on '2025-10-01' y Drop date on '2025-09-15'"
            }
            """));

  }

  @Test
  void updateTracker_UnmodifiableProperty() throws Exception {

    when(trackingService.updateTracker(eq("user"), any(Tracker.class)))
        .thenThrow(new UnmodifiableInstancePropertyException(I18NEntityConstants.TRACKER,
            I18NPropertyConstants.BOOK_ID, "book-1", "book-2"));

    mockMvc.perform(put("/api/v1/tracking/my-trackers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "bookId":"book-2",
                   "bookTitle":"Book 2",
                   "format":"EBOOK",
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "error":"Unmodifiable Tracker property: Book ID with actual value 'book-1' tried to update to 'book-2'"
            }
            """));

  }

  @Test
  void discardTracker_Ok() throws Exception {

    mockMvc.perform(delete("/api/v1/tracking/my-trackers/1")
            .with(USER))
        .andExpect(status().isNoContent());

  }

  @Test
  void discardTracker_NotFound() throws Exception {

    doThrow(new InstanceNotFoundException(I18NEntityConstants.TRACKER, 1))
        .when(trackingService).discardTracker("user", 1);

    mockMvc.perform(delete("/api/v1/tracking/my-trackers/1")
            .with(USER))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
               "error":"No Tracker found with key '1'"
            }
            """));

  }


  @Test
  void getTracker_Ok() throws Exception {

    Tracker tracker = createTrackerSample(1, "book-1", "Book 1");

    when(trackingService.getTracker("user", 1))
        .thenReturn(tracker);

    mockMvc.perform(get("/api/v1/tracking/my-trackers/1")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
                "id":1,
                "bookId":"book-1",
                "bookTitle":"Book 1",
                "format":"EBOOK",
                "status":"WANT_TO_READ",
                "rating":4,
                "criteriaRatings":{
                   "love":4,
                   "plot":3,
                   "ending":5
                },
                "reaction":"HAPPY",
                "favouriteCharacter":"Character 1",
                "favouriteShip":{
                   "characterA":"Character A",
                   "characterB":"Character B"
                },
                "favouriteChapters":[
                   "Chapter 1",
                   "Chapter 2"
                ],
                "history":[
                   {
                      "status":"WANT_TO_READ",
                      "date":"2025-01-01"
                   }
                ],
                "created":"2025-01-01T10:00:00Z",
                "modified":"2025-01-01T10:10:00Z"
             }
            """));

  }

  @Test
  void getTracker_NotFound() throws Exception {

    when(trackingService.getTracker("user", 1))
        .thenThrow(new InstanceNotFoundException(I18NEntityConstants.TRACKER, 1));

    mockMvc.perform(get("/api/v1/tracking/my-trackers/1")
            .with(USER))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
               "error":"No Tracker found with key '1'"
            }
            """));

  }

  @Test
  void getTrackerStatusByBook_Ok() throws Exception {

    when(trackingService.getBookTrackerStatus("user", "book-1"))
        .thenReturn(TrackerStatus.READING);

    mockMvc.perform(get("/api/v1/tracking/my-trackers/by-book/book-1/status")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().string("READING"));

  }

  @Test
  void getTrackerStatusByBook_NotFound() throws Exception {

    when(trackingService.getBookTrackerStatus("user", "book-1"))
        .thenThrow(new InstancePropertyNotFoundException(I18NEntityConstants.TRACKER,
            I18NPropertyConstants.BOOK_ID, "book-1"));

    mockMvc.perform(get("/api/v1/tracking/my-trackers/by-book/book-1/status")
            .with(USER))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
               "error":"No Tracker with Book ID 'book-1'"
            }
            """));

  }

  @Test
  void getTrackerByBook_Ok() throws Exception {

    Tracker tracker = createTrackerSample(1, "book-1", "Book 1");

    when(trackingService.getTrackerByBook("user", "book-1"))
        .thenReturn(tracker);

    mockMvc.perform(get("/api/v1/tracking/my-trackers/by-book/book-1")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
                "id":1,
                "bookId":"book-1",
                "bookTitle":"Book 1",
                "format":"EBOOK",
                "status":"WANT_TO_READ",
                "rating":4,
                "criteriaRatings":{
                   "love":4,
                   "plot":3,
                   "ending":5
                },
                "reaction":"HAPPY",
                "favouriteCharacter":"Character 1",
                "favouriteShip":{
                   "characterA":"Character A",
                   "characterB":"Character B"
                },
                "favouriteChapters":[
                   "Chapter 1",
                   "Chapter 2"
                ],
                "history":[
                   {
                      "status":"WANT_TO_READ",
                      "date":"2025-01-01"
                   }
                ],
                "created":"2025-01-01T10:00:00Z",
                "modified":"2025-01-01T10:10:00Z"
             }
            """));

  }

  @Test
  void getTrackerByBook_NotFound() throws Exception {

    when(trackingService.getTrackerByBook("user", "book-1"))
        .thenThrow(new InstancePropertyNotFoundException(I18NEntityConstants.TRACKER,
            I18NPropertyConstants.BOOK_ID, "book-1"));

    mockMvc.perform(get("/api/v1/tracking/my-trackers/by-book/book-1")
            .with(USER))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
               "error":"No Tracker with Book ID 'book-1'"
            }
            """));

  }

  @Test
  void searchTrackers_Ok() throws Exception {

    Tracker readingTracker = Tracker.builder()
        .id(1)
        .bookId("book-1")
        .bookTitle("Book 1")
        .username("user")
        .format(BookFormat.PRINTED)
        .status(TrackerStatus.READING)
        .rating(4)
        .startDate(LocalDate.parse("2025-01-03"))
        .created(OffsetDateTime.parse("2025-01-03T08:15:00Z"))
        .modified(OffsetDateTime.parse("2025-01-10T19:40:00Z"))
        .build();
    readingTracker.setHistory(List.of(
        TrackerStatusEvent.builder()
            .id(1)
            .tracker(readingTracker)
            .status(TrackerStatus.WANT_TO_READ)
            .date(LocalDate.parse("2024-12-20"))
            .sequence(1)
            .build(),
        TrackerStatusEvent.builder()
            .id(2)
            .tracker(readingTracker)
            .status(TrackerStatus.READING)
            .date(LocalDate.parse("2025-01-03"))
            .sequence(2)
            .build()
    ));

    Tracker finishedTracker = Tracker.builder()
        .id(2)
        .bookId("book-2")
        .bookTitle("Book 2")
        .username("user")
        .format(BookFormat.AUDIOBOOK)
        .status(TrackerStatus.FINISHED)
        .rating(5)
        .startDate(LocalDate.parse("2024-12-28"))
        .finishDate(LocalDate.parse("2025-01-04"))
        .created(OffsetDateTime.parse("2024-12-28T09:00:00Z"))
        .modified(OffsetDateTime.parse("2025-01-04T21:25:00Z"))
        .build();
    finishedTracker.setHistory(List.of(
        TrackerStatusEvent.builder()
            .id(3)
            .tracker(finishedTracker)
            .status(TrackerStatus.WANT_TO_READ)
            .date(LocalDate.parse("2024-12-18"))
            .sequence(1)
            .build(),
        TrackerStatusEvent.builder()
            .id(4)
            .tracker(finishedTracker)
            .status(TrackerStatus.READING)
            .date(LocalDate.parse("2024-12-28"))
            .sequence(2)
            .build(),
        TrackerStatusEvent.builder()
            .id(5)
            .tracker(finishedTracker)
            .status(TrackerStatus.FINISHED)
            .date(LocalDate.parse("2025-01-04"))
            .sequence(3)
            .build()
    ));

    PageResult<Tracker> trackers = PageResult.<Tracker>builder()
        .items(List.of(
            readingTracker,
            finishedTracker
        ))
        .pageNumber(0)
        .pageSize(20)
        .totalElements(2)
        .totalPages(1)
        .build();

    when(trackingService.searchTrackers(eq("user"), eq(TrackerStatus.READING),
        any(PageRequest.class))).thenReturn(trackers);

    mockMvc.perform(post("/api/v1/tracking/my-trackers/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "status":"READING",
                   "pageRequest":{
                      "page":0,
                      "size":20
                   }
                }
                """)
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
              "items":[
                 {
                    "id":1,
                    "bookId":"book-1",
                    "bookTitle":"Book 1",
                    "format":"PRINTED",
                    "status":"READING",
                    "rating":4,
                    "startDate":"2025-01-03"
                 },
                 {
                    "id":2,
                    "bookId":"book-2",
                    "bookTitle":"Book 2",
                    "format":"AUDIOBOOK",
                    "status":"FINISHED",
                    "rating":5,
                    "startDate":"2024-12-28",
                    "finishDate":"2025-01-04"
                 }
              ],
              "pageNumber":0,
              "pageSize":20,
              "totalElements":2,
              "totalPages":1
           }
            """));

    // Empty results
    when(trackingService.searchTrackers(eq("user"), eq(TrackerStatus.WANT_TO_READ),
        any(PageRequest.class))).thenReturn(PageResult.<Tracker>builder()
        .items(List.of())
        .pageNumber(0)
        .pageSize(20)
        .totalElements(0)
        .totalPages(0)
        .build());

    mockMvc.perform(post("/api/v1/tracking/my-trackers/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "status":"WANT_TO_READ"
                }
                """)
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));

  }

  @Test
  void searchTrackers_BadRequest() throws Exception {

    mockMvc.perform(post("/api/v1/tracking/my-trackers/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"status",
                     "message":"must not be null"
                  }
               ]
            }
            """));

    mockMvc.perform(post("/api/v1/tracking/my-trackers/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "status":"INVALID_STATUS",
                   "pageRequest":{
                      "page":-1,
                      "size":0
                   }
                }
                """)
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"status",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"pageRequest.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"pageRequest.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

  @Test
  void getMyTrackerStats_Ok() throws Exception {

    TrackerStats stats = TrackerStats.builder()
        .statuses(Map.of(
            "WANT_TO_READ", 3L,
            "READING", 1L
        ))
        .authors(Map.of("Brandon Sanderson", 2L))
        .genres(Map.of("FANTASY", 4L))
        .tropes(Map.of("HEROES_JOURNEY", 1L))
        .fromDate(LocalDate.parse("2024-01-01"))
        .build();

    when(trackingStatsService.getUserTrackingStats("user", 12))
        .thenReturn(stats);

    mockMvc.perform(get("/api/v1/tracking/my-trackers/stats")
            .param("monthsBack", "12")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "statuses":{
                  "WANT_TO_READ":3,
                  "READING":1
               },
               "authors":{
                  "Brandon Sanderson":2
               },
               "genres":{
                  "FANTASY":4
               },
               "tropes":{
                  "HEROES_JOURNEY":1
               },
               "fromDate":"2024-01-01"
            }
            """));

  }

  @Test
  void getMyTrackerStats_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/tracking/my-trackers/stats")
            .param("monthsBack", "invalid")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "error":"Method parameter 'monthsBack': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/tracking/my-trackers/stats")
            .param("monthsBack", "0")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"getMyTrackerStats.monthsBack",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

  private static Tracker createTrackerSample(Integer id, String bookId, String bookTitle) {

    Tracker tracker = Tracker.builder()
        .id(id)
        .bookId(bookId)
        .bookTitle(bookTitle)
        .username("user")
        .format(BookFormat.EBOOK)
        .status(TrackerStatus.WANT_TO_READ)
        .rating(4)
        .criteriaRatings(new CriteriaRatings(3, 5, 4))
        .reaction(BookReaction.HAPPY)
        .favouriteCharacter("Character 1")
        .favouriteShip(new CharacterRelationship("Character A", "Character B"))
        .favouriteChapters(List.of("Chapter 1", "Chapter 2"))
        .created(OffsetDateTime.parse("2025-01-01T10:00:00Z"))
        .modified(OffsetDateTime.parse("2025-01-01T10:10:00Z"))
        .build();

    List<TrackerStatusEvent> events = List.of(
        TrackerStatusEvent.builder()
            .id(1)
            .tracker(tracker)
            .status(TrackerStatus.WANT_TO_READ)
            .date(LocalDate.parse("2025-01-01"))
            .build()
    );

    tracker.setHistory(events);

    return tracker;

  }

}
