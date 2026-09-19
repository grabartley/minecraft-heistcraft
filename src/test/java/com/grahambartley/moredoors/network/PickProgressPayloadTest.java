package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.PinOutcome;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickProgressPayloadTest {

  @ParameterizedTest
  @EnumSource(PinOutcome.class)
  @DisplayName("every outcome survives the trip to the client")
  void roundTripsEveryOutcome(final PinOutcome outcome) {
    final PickProgressPayload sent = new PickProgressPayload(2, outcome);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickProgressPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickProgressPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("progress without an outcome is refused")
  void refusesProgressWithoutAnOutcome() {
    assertThrows(IllegalArgumentException.class, () -> new PickProgressPayload(1, null));
  }

  @Test
  @DisplayName("a negative count of set pins reads as none set")
  void treatsNegativeProgressAsNone() {
    assertEquals(0, new PickProgressPayload(-3, PinOutcome.SET).pinsSet());
  }

  @Test
  @DisplayName("an outcome the client does not know is refused rather than guessed")
  void refusesAnUnknownOutcome() {
    assertThrows(IllegalArgumentException.class, () -> PickProgressPayload.outcomeOf("PICKED"));
    assertThrows(IllegalArgumentException.class, () -> PickProgressPayload.outcomeOf(""));
  }
}
