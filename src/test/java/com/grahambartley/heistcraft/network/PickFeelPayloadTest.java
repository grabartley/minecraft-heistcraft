package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.pick.PickFinish;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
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
  @EnumSource(PickFinish.class)
  @DisplayName("every finish survives the trip to the client")
  void roundTripsEveryFinish(final PickFinish finish) {
    final PickFeelPayload sent = new PickFeelPayload(42, 0.25f, true, finish);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickFeelPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickFeelPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }

  @ParameterizedTest
  @CsvSource({"-1.0, 0.0", "0.4, 0.4", "7.0, 1.0"})
  @DisplayName("strain is always a fraction the screen can draw")
  void clampsTheStrain(final float given, final float expected) {
    assertEquals(expected, new PickFeelPayload(0, given, false, PickFinish.NONE).strain());
  }

  @Test
  @DisplayName("a turn is kept inside the lock's travel")
  void clampsTheTurn() {
    assertEquals(0, new PickFeelPayload(-3, 0.0f, false, PickFinish.NONE).turn());
    assertEquals(
        PickPuzzle.OPEN_TURN, new PickFeelPayload(999, 0.0f, false, PickFinish.NONE).turn());
  }

  @Test
  @DisplayName("a finish the client does not know is refused rather than guessed")
  void refusesAnUnknownFinish() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    buf.writeVarInt(0);
    buf.writeFloat(0.0f);
    buf.writeBoolean(false);
    buf.writeString("TELEPORTED");

    assertThrows(IllegalArgumentException.class, () -> PickFeelPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("a payload without a finish is refused")
  void refusesAMissingFinish() {
    assertThrows(IllegalArgumentException.class, () -> new PickFeelPayload(0, 0.0f, false, null));
  }
}
