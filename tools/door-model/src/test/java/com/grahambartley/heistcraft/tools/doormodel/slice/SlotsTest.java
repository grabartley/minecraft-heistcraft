package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
  void namesANewTextureWithTheGivenNameButKeepsAnExistingSlot() {
    final Slots slots = new Slots();
    assertEquals("particle", slots.slotOr("block/oak", "particle"));
    assertEquals("particle", slots.slotOr("block/oak", "other"));
    assertEquals("t1", slots.slot("block/iron"));
  }

  @Test
  void putReplacesASlotName() {
    final Slots slots = new Slots();
    slots.slot("block/oak");
    slots.put("block/oak", "panel");
    assertEquals("panel", slots.slot("block/oak"));
  }

  @Test
  void removeGivesBackTheSlotItDropped() {
    final Slots slots = new Slots();
    slots.slot("block/oak");
    assertEquals("t0", slots.remove("block/oak"));
    assertNull(slots.remove("block/oak"));
    assertEquals(Map.of(), slots.byTexture());
  }

  @Test
  void byTextureCannotBeChangedFromOutside() {
    final Slots slots = new Slots();
    slots.slot("block/oak");
    assertThrows(UnsupportedOperationException.class, () -> slots.byTexture().put("x", "y"));
  }
}
