package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.pick.PickControl;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickControlPayloadTest {

  @Test
  @DisplayName(
      "the angle the player aimed and the turn they asked for survive the trip to the server")
  void roundTripsTheControl() {
    final PickControlPayload sent = new PickControlPayload(4, new PickControl(120, true));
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
    buf.writeVarInt(400);
    buf.writeBoolean(true);

    assertEquals(new PickControl(180, true), PickControlPayload.CODEC.decode(buf).control());
  }

  @Test
  @DisplayName("a payload with no control reads as a resting pick")
  void aMissingControlRests() {
    assertEquals(PickControl.RESTING, new PickControlPayload(1, null).control());
  }
}
