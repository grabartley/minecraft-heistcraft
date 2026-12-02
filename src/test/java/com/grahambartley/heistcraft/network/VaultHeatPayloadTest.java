package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.heat.CleanRun;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import io.netty.buffer.Unpooled;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.PacketByteBuf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultHeatPayloadTest {

  static Stream<VaultHeatPayload> payloads() {
    return Stream.of(
        VaultHeatPayload.OUTSIDE,
        new VaultHeatPayload(
            true, 33, HeatBand.STIRRING, 25, 60, 90, CleanRun.SLIPPING, Optional.empty(), 0),
        new VaultHeatPayload(
            true,
            60,
            HeatBand.ALARM,
            25,
            60,
            90,
            CleanRun.BANKED,
            Optional.of(HeatSource.TOP_PRIZE),
            27));
  }

  @ParameterizedTest
  @MethodSource("payloads")
  @DisplayName("a heat reading survives the wire")
  void survivesTheWire(final VaultHeatPayload payload) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    VaultHeatPayload.CODEC.encode(buf, payload);
    assertEquals(payload, VaultHeatPayload.CODEC.decode(buf));
  }

  @Test
  @DisplayName("outside a vault there is nothing to show")
  void outsideShowsNothing() {
    assertFalse(VaultHeatPayload.OUTSIDE.inside());
  }
}
