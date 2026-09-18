package com.grahambartley.moredoors.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClientDoorLocksTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos FIRST = new BlockPos(1, 64, 1);
  private static final BlockPos SECOND = new BlockPos(2, 64, 2);

  private static DoorLockEntry fitted(final BlockPos pos, final boolean locked) {
    return new DoorLockEntry(pos, new DoorLock(ID, LockMetal.IRON, locked));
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

    locks.receive(false, List.of(new DoorLockEntry(FIRST, null)));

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
    assertTrue(locks.snapshot().isEmpty());
  }

  @Test
  @DisplayName("the snapshot the renderer walks lists every door the client knows a lock for")
  void snapshotListsEveryKnownLock() {
    final ClientDoorLocks locks = new ClientDoorLocks();
    locks.receive(true, List.of(fitted(FIRST, true), fitted(SECOND, false)));

    assertEquals(2, locks.snapshot().size());
  }
}
