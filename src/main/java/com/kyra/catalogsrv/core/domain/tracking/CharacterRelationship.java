package com.kyra.catalogsrv.core.domain.tracking;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CharacterRelationship {

  @Column(name = "ship_character_a", length = 50)
  private String characterA;


  @Column(name = "ship_character_b", length = 50)
  private String characterB;

}
