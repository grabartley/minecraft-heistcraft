package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PocketProgressPayloadTest {

  @ParameterizedTest
  @ValueSource(ints = {0, 40})
  @DisplayName("how long a lift takes survives the wire")
  void survivesTheWire(final int target) {
    final PocketProgressPayload payload = new PocketProgressPayload(300, target);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PocketProgressPayload.CODEC.encode(buf, payload);
    assertEquals(payload, PocketProgressPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("the end of a lift names the press it ends")
  void endsOnePress() {
    assertTrue(PocketProgressPayload.ended(3).over());
    assertEquals(3, PocketProgressPayload.ended(3).press());
    assertFalse(new PocketProgressPayload(3, 40).over());
  }
}
