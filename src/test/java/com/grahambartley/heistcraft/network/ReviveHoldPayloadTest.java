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
class ReviveHoldPayloadTest {

  @ParameterizedTest
  @ValueSource(ints = {ReviveHoldPayload.NOBODY, 0, 70_000})
  @DisplayName("who a player is reviving survives the wire")
  void survivesTheWire(final int target) {
    final ReviveHoldPayload payload = new ReviveHoldPayload(target);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    ReviveHoldPayload.CODEC.encode(buf, payload);
    assertEquals(payload, ReviveHoldPayload.CODEC.decode(buf));
  }
}
