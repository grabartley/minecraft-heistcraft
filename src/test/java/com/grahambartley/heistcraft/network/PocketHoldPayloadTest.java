package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PocketHoldPayloadTest {

  @ParameterizedTest
  @ValueSource(ints = {PocketHoldPayload.NOBODY, 0, 70_000})
  @DisplayName("whose pocket a player is in survives the wire")
  void survivesTheWire(final int target) {
    final PocketHoldPayload payload = new PocketHoldPayload(300, target);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PocketHoldPayload.CODEC.encode(buf, payload);
    assertEquals(payload, PocketHoldPayload.CODEC.decode(buf));
  }
}
