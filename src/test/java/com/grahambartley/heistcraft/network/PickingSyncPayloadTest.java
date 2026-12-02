package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickingSyncPayloadTest {

  private static final UUID BURGLAR = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @Test
  @DisplayName("a picker survives the trip to the client")
  void roundTripsThroughTheCodec() {
    final PickingSyncPayload sent = new PickingSyncPayload(List.of(BURGLAR));
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickingSyncPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickingSyncPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }

  @Test
  @DisplayName("nobody picking round trips as an empty list rather than as nothing")
  void roundTripsAnEmptyList() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickingSyncPayload.CODEC.encode(buf, PickingSyncPayload.of(Set.of()));

    assertTrue(PickingSyncPayload.CODEC.decode(buf).pickers().isEmpty());
    assertEquals(0, buf.readableBytes());
  }

  @Test
  @DisplayName("a payload without a list is refused")
  void refusesAMissingList() {
    assertThrows(IllegalArgumentException.class, () -> new PickingSyncPayload(null));
  }

  @Test
  @DisplayName("more pickers than fit in a packet are trimmed rather than overflowing it")
  void trimsAnImpossibleCrowd() {
    final Set<UUID> crowd =
        IntStream.range(0, PickingSyncPayload.MOST_PICKERS_IN_ONE_PACKET + 10)
            .mapToObj(index -> UUID.randomUUID())
            .collect(java.util.stream.Collectors.toSet());

    assertEquals(
        PickingSyncPayload.MOST_PICKERS_IN_ONE_PACKET,
        PickingSyncPayload.of(crowd).pickers().size());
  }

  @Test
  @DisplayName("the payload carries the mod's picking channel")
  void carriesItsChannel() {
    assertEquals(PickingSyncPayload.ID, new PickingSyncPayload(List.of()).getId());
  }
}
