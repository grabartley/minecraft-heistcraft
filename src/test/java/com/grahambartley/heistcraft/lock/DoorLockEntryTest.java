package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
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
    final DoorLockEntry entry =
        DoorLockEntry.fitted(POS, new DoorLock(ID, LockMetal.GOLD, true), List.of(POS));

    assertFalse(entry.isRemoval());
    assertEquals(POS, entry.pos());
  }

  @Test
  @DisplayName("an entry keeps its door when the caller's position moves on")
  void anEntryKeepsItsPositionWhenTheCallerReusesIt() {
    final BlockPos.Mutable walking = POS.mutableCopy();
    final DoorLockEntry entry = DoorLockEntry.removed(walking);

    walking.move(1, 0, 0);

    assertEquals(POS, entry.pos());
  }

  @Test
  @DisplayName("an entry with no lock tells the client to forget that door")
  void anEntryWithoutALockIsARemoval() {
    assertTrue(DoorLockEntry.removed(POS).isRemoval());
  }

  @Test
  @DisplayName("an entry always needs the position it is talking about")
  void refusesToExistWithoutAPosition() {
    assertThrows(IllegalArgumentException.class, () -> DoorLockEntry.removed(null));
  }

  @Test
  @DisplayName("a fitted entry keeps the cells its lock guards")
  void aFittedEntryKeepsItsGuardedCells() {
    final List<BlockPos> cells = List.of(POS, POS.up());

    assertEquals(
        cells, DoorLockEntry.fitted(POS, new DoorLock(ID, LockMetal.GOLD, true), cells).guards());
  }

  @Test
  @DisplayName("a removal guards nothing, whatever it was built with")
  void aRemovalGuardsNothing() {
    assertEquals(List.of(), new DoorLockEntry(POS, null, List.of(POS, POS.up())).guards());
  }

  @Test
  @DisplayName("a fitted entry always carries the lock that was fitted")
  void aFittedEntryNeedsALock() {
    assertThrows(
        IllegalArgumentException.class, () -> DoorLockEntry.fitted(POS, null, List.of(POS)));
  }
}
