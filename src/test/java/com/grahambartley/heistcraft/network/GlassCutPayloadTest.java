package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GlassCutPayloadTest {

  private static GlassCutPayload overTheWire(final GlassCutPayload payload) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    GlassCutPayload.CODEC.encode(buf, payload);
    return GlassCutPayload.CODEC.decode(buf);
  }

  @Test
  @DisplayName("a running cut survives the wire")
  void aRunningCutSurvivesTheWire() {
    final GlassCutPayload cut =
        new GlassCutPayload(7, new BlockPos(-3, 64, 900), Direction.WEST, 0.4375f, 160, 12);
    assertEquals(cut, overTheWire(cut));
    assertFalse(cut.over());
  }

  @Test
  @DisplayName("the end of a cut names its cutter and is over")
  void theEndNamesItsCutter() {
    final GlassCutPayload end = overTheWire(GlassCutPayload.ended(7));
    assertEquals(7, end.cutter());
    assertTrue(end.over());
  }
}
