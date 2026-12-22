package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WantedLevelPayloadTest {

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3})
  @DisplayName("a wanted level survives the wire")
  void survivesTheWire(final int level) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    WantedLevelPayload.CODEC.encode(buf, new WantedLevelPayload(level));
    assertEquals(new WantedLevelPayload(level), WantedLevelPayload.CODEC.decode(buf));
  }
}
