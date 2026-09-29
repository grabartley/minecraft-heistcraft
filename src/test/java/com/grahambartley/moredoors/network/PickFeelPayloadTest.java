package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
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
    final PickFeelPayload sent = new PickFeelPayload(feel, 7, 0.5f, 0.25f, 0b101);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickFeelPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickFeelPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }

  @ParameterizedTest
  @CsvSource({"-1.0, 0.0", "0.4, 0.4", "7.0, 1.0"})
  @DisplayName("closeness and strain are always fractions the screen can draw")
  void clampsTheFractions(final float given, final float expected) {
    final PickFeelPayload payload = new PickFeelPayload(PinFeel.BINDING, 0, given, given, 0);

    assertEquals(expected, payload.closeness());
    assertEquals(expected, payload.strain());
  }

  @Test
  @DisplayName("a lift is kept inside a pin's travel")
  void clampsTheLift() {
    assertEquals(0, new PickFeelPayload(PinFeel.SPRINGY, -3, 0.0f, 0.0f, 0).lift());
    assertEquals(
        PuzzleDifficulty.LIFT_TOP, new PickFeelPayload(PinFeel.SPRINGY, 99, 0.0f, 0.0f, 0).lift());
  }

  @Test
  @DisplayName("set pins beyond the most a lock can have are ignored")
  void masksThePinsSet() {
    assertEquals(0xFF, new PickFeelPayload(PinFeel.SET, 0, 0.0f, 0.0f, -1).setMask());
  }

  @Test
  @DisplayName("a feel the client does not know is refused rather than guessed")
  void refusesAnUnknownFeel() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    buf.writeString("SCORCHING");
    buf.writeVarInt(0);
    buf.writeFloat(0.0f);
    buf.writeFloat(0.0f);
    buf.writeVarInt(0);

    assertThrows(IllegalArgumentException.class, () -> PickFeelPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("a payload without a feel is refused")
  void refusesAMissingFeel() {
    assertThrows(IllegalArgumentException.class, () -> new PickFeelPayload(null, 0, 0.0f, 0.0f, 0));
  }
}
