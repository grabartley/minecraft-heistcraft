package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import com.grahambartley.moredoors.lock.LockMetal;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorLockSyncPayloadTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  private static Stream<DoorLockSyncPayload> payloads() {
    return Stream.of(
        DoorLockSyncPayload.snapshot(List.of()),
        DoorLockSyncPayload.snapshot(
            List.of(
                new DoorLockEntry(new BlockPos(1, 2, 3), new DoorLock(ID, LockMetal.GOLD, true)),
                new DoorLockEntry(
                    new BlockPos(-40, 70, 900), new DoorLock(ID, LockMetal.NETHERITE, false)))),
        DoorLockSyncPayload.delta(
            new DoorLockEntry(new BlockPos(0, 0, 0), new DoorLock(ID, LockMetal.IRON, false))),
        DoorLockSyncPayload.delta(new DoorLockEntry(new BlockPos(7, 8, 9), null)));
  }

  @ParameterizedTest
  @MethodSource("payloads")
  @DisplayName("a lock sync survives a round trip over the wire unchanged")
  void roundTripsOverTheWire(final DoorLockSyncPayload payload) {
    final PacketByteBuf buffer = new PacketByteBuf(Unpooled.buffer());
    DoorLockSyncPayload.CODEC.encode(buffer, payload);

    assertEquals(payload, DoorLockSyncPayload.CODEC.decode(buffer));
  }

  @Test
  @DisplayName("a snapshot replaces everything the client knew, a delta does not")
  void onlyASnapshotReplacesEverything() {
    assertTrue(DoorLockSyncPayload.snapshot(List.of()).replacesEverything());
    assertEquals(
        false,
        DoorLockSyncPayload.delta(new DoorLockEntry(new BlockPos(0, 0, 0), null))
            .replacesEverything());
  }
}
