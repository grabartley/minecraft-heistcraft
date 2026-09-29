package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorLockBroadcasterTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @Test
  @DisplayName("an empty world sends an empty snapshot rather than nothing at all")
  void turnsNoLocksIntoNoEntries() {
    assertTrue(DoorLockBroadcaster.entriesOf(Map.of(), anchor -> List.of(anchor)).isEmpty());
  }

  @Test
  @DisplayName(
      "every stored lock becomes one entry keyed by its door, carrying the cells it guards")
  void turnsEveryStoredLockIntoAnEntry() {
    final BlockPos pos = new BlockPos(3, 64, 9);
    final DoorLock lock = new DoorLock(ID, LockMetal.COPPER, true);

    assertEquals(
        List.of(DoorLockEntry.fitted(pos, lock, List.of(pos, pos.up()))),
        DoorLockBroadcaster.entriesOf(Map.of(pos, lock), anchor -> List.of(anchor, anchor.up())));
  }
}
