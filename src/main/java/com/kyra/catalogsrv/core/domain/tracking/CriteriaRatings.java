package com.kyra.catalogsrv.core.domain.tracking;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Range;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CriteriaRatings {

  @Range(min = 1, max = 5)
  @Column(name = "plot_rating")
  private Integer plot;

  @Range(min = 1, max = 5)
  @Column(name = "ending_rating")
  private Integer ending;

  @Range(min = 1, max = 5)
  @Column(name = "love_rating")
  private Integer love;

}
