package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ConfigWireSectionTest {

  private static final PacketCodec<PacketByteBuf, Integer> WEIGHT = PacketCodecs.VAR_INT.cast();

  private static final ConfigWireSection<Integer> SECTION =
      new ConfigWireSection<>(
          WEIGHT,
          config -> config.loot().worldLootWeight(),
          (config, weight) -> config.withLoot(config.loot().withWorldLootWeight(weight)));

  @Test
  @DisplayName("a section lands on the base it is decoded onto, leaving other sections alone")
  void decodesOntoItsBase() {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    final MoreDoorsConfig base =
        MoreDoorsConfig.DEFAULT.withLoot(new LootConfig(false, 100, false, false));

    SECTION.encode(
        buf, MoreDoorsConfig.DEFAULT.withLoot(LootConfig.DEFAULT.withWorldLootWeight(7)));

    assertEquals(7, SECTION.decode(buf, base).loot().worldLootWeight());
    assertEquals(0, buf.readableBytes());
  }
}
