package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.PickControl;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickControlPayloadTest {

  @Test
  @DisplayName("the pin, tension, and lift the player chose survive the trip to the server")
  void roundTripsTheControl() {
    final PickControlPayload sent = new PickControlPayload(4, new PickControl(2, 3, 11));
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickControlPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickControlPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }

  @Test
  @DisplayName("a control claiming values outside the lock is pulled back inside it on arrival")
  void clampsWhatArrives() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    buf.writeVarInt(4);
    buf.writeVarInt(-7);
    buf.writeVarInt(400);
    buf.writeVarInt(-1);

    assertEquals(new PickControl(0, 5, 0), PickControlPayload.CODEC.decode(buf).control());
  }

  @Test
  @DisplayName("a payload with no control reads as a resting pick")
  void aMissingControlRests() {
    assertEquals(PickControl.RESTING, new PickControlPayload(1, null).control());
  }
}
