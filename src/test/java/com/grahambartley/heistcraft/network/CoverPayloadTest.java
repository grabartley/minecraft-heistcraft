package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.disguise.CoverState;
import io.netty.buffer.Unpooled;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CoverPayloadTest {

  static Stream<CoverPayload> payloads() {
    return Stream.of(
        CoverPayload.NONE,
        new CoverPayload(CoverState.HELD, 0),
        new CoverPayload(CoverState.HELD, 73),
        new CoverPayload(CoverState.BLOWN, 100));
  }

  @ParameterizedTest
  @MethodSource("payloads")
  @DisplayName("a cover reading survives the wire")
  void survivesTheWire(final CoverPayload payload) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    CoverPayload.CODEC.encode(buf, payload);
    assertEquals(payload, CoverPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("with no disguise there is nothing to show")
  void noneShowsNothing() {
    assertEquals(CoverState.NONE, CoverPayload.NONE.state());
    assertEquals(0, CoverPayload.NONE.suspicion());
  }
}
