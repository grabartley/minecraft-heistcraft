package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.attachment.DoorAttachmentStore;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SaloonRestsTest {

  private static final BlockPos LEAF = new BlockPos(4, 64, -9);
  private static final long NOW = 1000L;

  private static DoorAttachmentStore<Long> store() {
    return new DoorAttachmentStore<>(SaloonRests.TYPE);
  }

  @Test
  @DisplayName("a leaf with no deadline is due, so a leaf left open by a restart still rests")
  void aLeafWithNoDeadlineIsDue() {
    assertTrue(SaloonRests.isDue(store(), LEAF, NOW));
  }

  @Test
  @DisplayName("a leaf pushed a moment ago is not due, so its window is not cut short")
  void aLeafPushedAMomentAgoIsNotDue() {
    final DoorAttachmentStore<Long> store = store();
    SaloonRests.restAt(store, LEAF, NOW + SaloonDoorBlock.RETURN_TO_REST_TICKS);

    assertFalse(SaloonRests.isDue(store, LEAF, NOW));
  }

  @Test
  @DisplayName("a leaf is due the moment its deadline arrives rather than a tick later")
  void aLeafIsDueTheMomentItsDeadlineArrives() {
    final DoorAttachmentStore<Long> store = store();
    SaloonRests.restAt(store, LEAF, NOW);

    assertTrue(SaloonRests.isDue(store, LEAF, NOW));
  }

  @Test
  @DisplayName("pushing a leaf again replaces its deadline rather than keeping the older one")
  void pushingALeafAgainReplacesItsDeadline() {
    final DoorAttachmentStore<Long> store = store();
    SaloonRests.restAt(store, LEAF, NOW);
    SaloonRests.restAt(store, LEAF, NOW + SaloonDoorBlock.RETURN_TO_REST_TICKS);

    assertFalse(SaloonRests.isDue(store, LEAF, NOW));
  }

  @Test
  @DisplayName("a settled leaf keeps no deadline behind it, so the store does not grow forever")
  void aSettledLeafKeepsNoDeadlineBehindIt() {
    final DoorAttachmentStore<Long> store = store();
    SaloonRests.restAt(store, LEAF, NOW + SaloonDoorBlock.RETURN_TO_REST_TICKS);

    SaloonRests.settled(store, LEAF);

    assertTrue(store.get(LEAF).isEmpty(), "a settled leaf left its deadline in the store");
  }

  @Test
  @DisplayName("one leaf's deadline says nothing about the leaf next to it")
  void oneLeafsDeadlineSaysNothingAboutItsNeighbour() {
    final DoorAttachmentStore<Long> store = store();
    SaloonRests.restAt(store, LEAF, NOW + SaloonDoorBlock.RETURN_TO_REST_TICKS);

    assertTrue(SaloonRests.isDue(store, LEAF.east(), NOW));
  }
}
