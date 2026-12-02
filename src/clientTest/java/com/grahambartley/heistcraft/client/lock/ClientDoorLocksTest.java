package com.grahambartley.heistcraft.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLockEntry;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClientDoorLocksTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos FIRST = new BlockPos(1, 64, 1);
  private static final BlockPos SECOND = new BlockPos(2, 64, 2);

  private static DoorLockEntry fitted(final BlockPos pos, final boolean locked) {
    return DoorLockEntry.fitted(
        pos, new DoorLock(ID, LockMetal.IRON, locked), List.of(pos, pos.up()));
  }

  @Test
  @DisplayName("a door the server has not mentioned carries no lock")
  void knowsNothingToStartWith() {
    assertEquals(Optional.empty(), new ClientDoorLocks().at(FIRST));
  }

  @Test
  @DisplayName("a delta adds the lock it names without disturbing the others")
  void aDeltaAddsOneLock() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, false)));

    locks.receive(false, List.of(fitted(SECOND, true)));

    assertEquals(2, locks.size());
    assertTrue(locks.at(FIRST).isPresent());
    assertTrue(locks.at(SECOND).orElseThrow().locked());
  }

  @Test
  @DisplayName("a delta with no lock forgets that door")
  void aDeltaWithoutALockForgetsTheDoor() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true), fitted(SECOND, true)));

    locks.receive(false, List.of(DoorLockEntry.removed(FIRST)));

    assertEquals(Optional.empty(), locks.at(FIRST));
    assertEquals(1, locks.size());
  }

  @Test
  @DisplayName("a delta re-stating a door replaces what was known about it")
  void aDeltaReplacesWhatWasKnown() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true)));

    locks.receive(false, List.of(fitted(FIRST, false)));

    assertEquals(false, locks.at(FIRST).orElseThrow().locked());
  }

  @Test
  @DisplayName("a snapshot throws away everything the client knew before it")
  void aSnapshotReplacesEverything() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true)));

    locks.receive(true, List.of(fitted(SECOND, true)));

    assertEquals(Optional.empty(), locks.at(FIRST));
    assertEquals(1, locks.size());
  }

  @Test
  @DisplayName("leaving the server leaves no locks drawn on the next world")
  void clearingForgetsEverything() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true), fitted(SECOND, false)));

    locks.clear();

    assertEquals(0, locks.size());
    assertTrue(locks.drawable().isEmpty());
  }

  @Test
  @DisplayName("the map the renderer walks lists every door the client knows a lock for")
  void theDrawableMapListsEveryKnownLock() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true), fitted(SECOND, false)));

    assertEquals(2, locks.drawable().size());
    assertTrue(locks.drawable().containsKey(FIRST));
    assertTrue(locks.drawable().containsKey(SECOND));
  }

  @Test
  @DisplayName("the map the renderer walks is never changed under it by an arriving packet")
  void theDrawableMapIsNotMutatedByALaterPacket() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true)));
    final var beingDrawn = locks.drawable();

    locks.receive(false, List.of(fitted(SECOND, true), DoorLockEntry.removed(FIRST)));

    assertEquals(1, beingDrawn.size());
    assertTrue(beingDrawn.containsKey(FIRST));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1})
  @DisplayName("either half of a door finds the lock anchored to its lower half")
  void everyGuardedCellFindsItsLock(final int above) {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true)));

    assertTrue(locks.guarding(FIRST.up(above)).orElseThrow().locked());
  }

  @Test
  @DisplayName("every cell of a wide door finds the one lock at its origin")
  void aWideDoorsCellsAllFindTheOriginsLock() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    final BlockPos farCorner = FIRST.east(2).up(3);
    locks.receive(
        true,
        List.of(
            DoorLockEntry.fitted(
                FIRST, new DoorLock(ID, LockMetal.GOLD, true), List.of(FIRST, farCorner))));

    assertEquals(LockMetal.GOLD, locks.guarding(farCorner).orElseThrow().metal());
  }

  @Test
  @DisplayName("a cell no lock guards finds no lock, even beside a locked door")
  void anUnguardedCellFindsNothing() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true)));

    assertEquals(Optional.empty(), locks.guarding(FIRST.up(2)));
    assertEquals(Optional.empty(), locks.guarding(FIRST.east()));
  }

  @Test
  @DisplayName("a lock taken off a door stops guarding the cells it used to guard")
  void aRemovedLockGuardsNothing() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true)));

    locks.receive(false, List.of(DoorLockEntry.removed(FIRST)));

    assertEquals(Optional.empty(), locks.guarding(FIRST.up()));
  }
}
