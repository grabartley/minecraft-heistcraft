package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.PinFeel;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickFeelPayloadTest {

  @ParameterizedTest
  @EnumSource(PinFeel.class)
  @DisplayName("every feel survives the trip to the client")
  void roundTripsEveryFeel(final PinFeel feel) {
    final PickFeelPayload sent = new PickFeelPayload(feel, 0.5f, 2);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickFeelPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickFeelPayload.CODEC.decode(buf));
  }

  @ParameterizedTest
  @CsvSource({"-1.0, 0.0", "0.0, 0.0", "0.4, 0.4", "1.0, 1.0", "7.0, 1.0"})
  @DisplayName("the hold is always a fraction the screen can draw")
  void clampsTheHold(final float settle, final float expected) {
    assertEquals(expected, new PickFeelPayload(PinFeel.COLD, settle, 0).settle());
  }

  @Test
  @DisplayName("a negative pin count reads as none set")
  void clampsThePinsSet() {
    assertEquals(0, new PickFeelPayload(PinFeel.COLD, 0.0f, -3).pinsSet());
  }

  @Test
  @DisplayName("a feel the client does not know is refused rather than guessed")
  void refusesAnUnknownFeel() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    buf.writeString("SCORCHING");
    buf.writeFloat(0.0f);
    buf.writeVarInt(0);

    assertThrows(IllegalArgumentException.class, () -> PickFeelPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("a payload without a feel is refused")
  void refusesAMissingFeel() {
    assertThrows(IllegalArgumentException.class, () -> new PickFeelPayload(null, 0.0f, 0));
  }
}
