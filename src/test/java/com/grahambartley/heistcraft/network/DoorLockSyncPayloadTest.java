package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLockEntry;
import com.grahambartley.heistcraft.lock.LockMetal;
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
        new DoorLockSyncPayload(true, List.of()),
        new DoorLockSyncPayload(
            true,
            List.of(
                DoorLockEntry.fitted(
                    new BlockPos(1, 2, 3),
                    new DoorLock(ID, LockMetal.GOLD, true),
                    List.of(new BlockPos(1, 2, 3), new BlockPos(1, 3, 3))),
                DoorLockEntry.fitted(
                    new BlockPos(-40, 70, 900),
                    new DoorLock(ID, LockMetal.NETHERITE, false),
                    List.of()))),
        DoorLockSyncPayload.delta(
            DoorLockEntry.fitted(
                new BlockPos(0, 0, 0), new DoorLock(ID, LockMetal.IRON, false), List.of())),
        DoorLockSyncPayload.delta(DoorLockEntry.removed(new BlockPos(7, 8, 9))));
  }

  @ParameterizedTest
  @MethodSource("payloads")
  @DisplayName("a lock sync survives a round trip over the wire unchanged")
  void roundTripsOverTheWire(final DoorLockSyncPayload payload) {
    final PacketByteBuf buffer = new PacketByteBuf(Unpooled.buffer());
    DoorLockSyncPayload.CODEC.encode(buffer, payload);

    assertEquals(payload, DoorLockSyncPayload.CODEC.decode(buffer));
    assertEquals(0, buffer.readableBytes());
  }

  @Test
  @DisplayName("a snapshot replaces everything the client knew, a delta does not")
  void onlyASnapshotReplacesEverything() {
    assertTrue(new DoorLockSyncPayload(true, List.of()).replacesEverything());
    assertEquals(
        false,
        DoorLockSyncPayload.delta(DoorLockEntry.removed(new BlockPos(0, 0, 0)))
            .replacesEverything());
  }
}
