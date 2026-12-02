package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultBandPayloadTest {

  private static RegistryByteBuf buffer() {
    return new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);
  }

  @ParameterizedTest
  @EnumSource(HeatBand.class)
  @DisplayName("every band survives the trip to the client")
  void roundTripsEveryBand(final HeatBand band) {
    final RegistryByteBuf buf = buffer();
    VaultBandPayload.CODEC.encode(buf, new VaultBandPayload(band));

    assertEquals(new VaultBandPayload(band), VaultBandPayload.CODEC.decode(buf));
    assertEquals(0, buf.readableBytes());
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 4, 99})
  @DisplayName("an unknown band reads as quiet")
  void unknownBandIsQuiet(final int index) {
    final RegistryByteBuf buf = buffer();
    buf.writeVarInt(index);

    assertEquals(HeatBand.QUIET, VaultBandPayload.CODEC.decode(buf).band());
  }
}
