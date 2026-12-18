package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.crew.CrewMate;
import com.grahambartley.heistcraft.crew.CrewState;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrewSyncPayloadTest {

  private static CrewSyncPayload roundTrip(final CrewSyncPayload payload) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    CrewSyncPayload.CODEC.encode(buf, payload);
    final CrewSyncPayload decoded = CrewSyncPayload.CODEC.decode(buf);
    assertEquals(0, buf.readableBytes());
    return decoded;
  }

  @Test
  @DisplayName("the crew list crosses the wire in order")
  void wire() {
    final CrewSyncPayload payload =
        new CrewSyncPayload(
            List.of(
                new CrewMate(new UUID(0, 1), "Ada", CrewState.FINE),
                new CrewMate(new UUID(0, 2), "Ben", CrewState.OUT)));

    assertEquals(payload, roundTrip(payload));
  }

  @Test
  @DisplayName("a player with no crew is sent an empty list")
  void noCrew() {
    assertTrue(roundTrip(CrewSyncPayload.NO_CREW).mates().isEmpty());
  }
}
