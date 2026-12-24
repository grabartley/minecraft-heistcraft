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
class PocketProgressPayloadTest {

  @ParameterizedTest
  @ValueSource(ints = {0, 40})
  @DisplayName("how long a lift takes survives the wire")
  void survivesTheWire(final int target) {
    final PocketProgressPayload payload = new PocketProgressPayload(target);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PocketProgressPayload.CODEC.encode(buf, payload);
    assertEquals(payload, PocketProgressPayload.CODEC.decode(buf));
  }
}
