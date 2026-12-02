package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.DoorLockSyncPayload;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;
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
  @DisplayName("more locks than one packet holds all reach the client, and only the first wipes")
  void aBigWorldSplitsWithoutLosingALock() {
    final DoorLock lock = new DoorLock(ID, LockMetal.COPPER, true);
    final List<DoorLockEntry> entries =
        IntStream.range(0, DoorLockBroadcaster.MOST_ENTRIES_IN_ONE_PACKET + 1)
            .mapToObj(x -> new BlockPos(x, 64, 0))
            .map(pos -> DoorLockEntry.fitted(pos, lock, List.of(pos, pos.up())))
            .toList();

    final List<DoorLockSyncPayload> payloads =
        DoorLockBroadcaster.batches(entries, DoorLockBroadcaster.MOST_ENTRIES_IN_ONE_PACKET);

    assertEquals(entries, payloads.stream().flatMap(batch -> batch.entries().stream()).toList());
    assertTrue(payloads.get(0).replacesEverything());
    payloads.stream().skip(1).forEach(batch -> assertFalse(batch.replacesEverything()));
    payloads.forEach(
        batch ->
            assertTrue(batch.entries().size() <= DoorLockBroadcaster.MOST_ENTRIES_IN_ONE_PACKET));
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
