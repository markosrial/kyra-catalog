package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kyra.catalogsrv.common.validations.anotations.ValidEnum;
import com.kyra.catalogsrv.core.domain.tracking.BookFormat;
import com.kyra.catalogsrv.core.domain.tracking.BookReaction;
import com.kyra.catalogsrv.core.domain.tracking.TrackerStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Range;

@Getter
@Setter
public class TrackerDto {

  private Integer id;

  @NotBlank
  private String bookId;

  @NotBlank
  @Size(min = 1, max = 200)
  private String bookTitle;

  @NotNull
  @ValidEnum(enumClass = BookFormat.class)
  private String format;

  @NotNull
  @ValidEnum(enumClass = TrackerStatus.class)
  private String status;

  @Range(min = 1, max = 5)
  private Integer rating;

  @Valid
  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private CriteriaRatingsDto criteriaRatings;

  @ValidEnum(enumClass = BookReaction.class)
  private String reaction;

  @Size(min = 1, max = 50)
  private String favouriteCharacter;

  @Valid
  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private CharacterRelationshipDto favouriteShip;

  private List<@NotBlank String> favouriteChapters;

  private LocalDate startDate;

  private LocalDate finishDate;

  private LocalDate dropDate;

  private List<TrackerStatusEventDto> history;

  private OffsetDateTime created;

  private OffsetDateTime modified;

}
