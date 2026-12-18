package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SlotsTest {

  @Test
  void numbersEachNewTextureInTheOrderItIsSeen() {
    final Slots slots = new Slots();
    assertEquals("t0", slots.slot("block/oak"));
    assertEquals("t1", slots.slot("block/iron"));
    assertEquals("t0", slots.slot("block/oak"));
    assertEquals(Map.of("block/oak", "t0", "block/iron", "t1"), slots.byTexture());
    assertEquals(List.of("block/oak", "block/iron"), List.copyOf(slots.byTexture().keySet()));
  }

  @Test
  void byTextureCannotBeChangedFromOutside() {
    final Slots slots = new Slots();
    slots.slot("block/oak");
    assertThrows(UnsupportedOperationException.class, () -> slots.byTexture().put("x", "y"));
  }
}
