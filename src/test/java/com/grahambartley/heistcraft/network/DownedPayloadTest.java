package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DownedPayloadTest {

  @ParameterizedTest(name = "{0} of {1} left, {2} revived by {3}")
  @CsvSource({
    "0, 0, 0, '', false, false",
    "600, 600, 0, '', true, false",
    "412, 900, 31, Ann, true, true",
    "0, 0, 12, Ben, false, true"
  })
  @DisplayName("what a player sees while down or reviving survives the wire")
  void survivesTheWire(
      final int left,
      final int total,
      final int revived,
      final String other,
      final boolean down,
      final boolean reviving) {
    final DownedPayload payload = new DownedPayload(left, total, revived, other);
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    DownedPayload.CODEC.encode(buf, payload);
    final DownedPayload read = DownedPayload.CODEC.decode(buf);
    assertEquals(payload, read);
    assertEquals(down, read.down());
    assertEquals(reviving, read.reviving());
  }
}
