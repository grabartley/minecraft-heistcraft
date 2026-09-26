package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickTensionPayloadTest {

  @Test
  @DisplayName("where the pick sits and whether it is held survive the trip to the server")
  void roundTripsThroughTheCodec() {
    final PickTensionPayload sent = new PickTensionPayload(3, 42, true);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    PickTensionPayload.CODEC.encode(buf, sent);

    assertEquals(sent, PickTensionPayload.CODEC.decode(buf));
  }

  @ParameterizedTest
  @CsvSource({"-2147483648, 0", "-1, 0", "0, 0", "100, 100", "101, 100", "2147483647, 100"})
  @DisplayName("a position no pick could reach is pulled back onto the track")
  void clampsThePositionOntoTheTrack(final int position, final int expected) {
    assertEquals(expected, new PickTensionPayload(1, position, true).position());
  }

  @Test
  @DisplayName("a forged position is clamped on decode as well, before the server reads it")
  void clampsAForgedPositionOnDecode() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    buf.writeVarInt(1);
    buf.writeVarInt(Integer.MAX_VALUE);
    buf.writeBoolean(true);

    assertEquals(PuzzleDifficulty.TRACK_LENGTH, PickTensionPayload.CODEC.decode(buf).position());
  }
}
