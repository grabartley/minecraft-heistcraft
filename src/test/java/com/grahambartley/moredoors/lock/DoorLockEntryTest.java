package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorLockEntryTest {

  private static final BlockPos POS = new BlockPos(4, 70, -12);
  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @Test
  @DisplayName("an entry carrying a lock describes a door that has one")
  void anEntryWithALockIsNotARemoval() {
    final DoorLockEntry entry = new DoorLockEntry(POS, new DoorLock(ID, LockMetal.GOLD, true));

    assertFalse(entry.isRemoval());
    assertEquals(POS, entry.pos());
  }

  @Test
  @DisplayName("an entry with no lock tells the client to forget that door")
  void anEntryWithoutALockIsARemoval() {
    assertTrue(new DoorLockEntry(POS, null).isRemoval());
  }

  @Test
  @DisplayName("an entry always needs the position it is talking about")
  void refusesToExistWithoutAPosition() {
    assertThrows(IllegalArgumentException.class, () -> new DoorLockEntry(null, null));
  }
}
