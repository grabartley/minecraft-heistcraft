package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickPinPayloadTest {

  @Test
  @DisplayName("a submission survives the trip to the server")
  void roundTripsThroughTheCodec() {
    final PickPinPayload sent = new PickPinPayload(7, 2, 63);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickPinPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickPinPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("the payload carries the mod's submission channel")
  void carriesItsChannel() {
    assertEquals(PickPinPayload.ID, new PickPinPayload(1, 0, 0).getId());
  }
}
