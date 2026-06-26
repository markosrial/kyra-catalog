
package com.kyra.catalogsrv.core.domain.tracking;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookReaction {
  CRYING("\uD83D\uDE2D"),
  HAPPY("\uD83D\uDE0A"),
  LAUGHING("\uD83E\uDD23"),
  SAD("\uD83D\uDE1E"),
  THINKING("\uD83E\uDD14");

  private String emoji;

}
