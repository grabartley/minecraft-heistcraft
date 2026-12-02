package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorOpeningsTest {

  @Test
  @DisplayName("every listener hears an opening, in the order they registered")
  void tellsEveryListenerInOrder() {
    final DoorOpenings openings = new DoorOpenings();
    final List<String> heard = new ArrayList<>();
    openings.register((world, structure, opener) -> heard.add("first"));
    openings.register((world, structure, opener) -> heard.add("second"));

    openings.opened(null, null, null);

    assertEquals(List.of("first", "second"), heard);
  }

  @Test
  @DisplayName("a null listener is refused when it registers, not when a door opens")
  void refusesANullListener() {
    final DoorOpenings openings = new DoorOpenings();

    assertThrows(NullPointerException.class, () -> openings.register(null));
  }
}
