package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;

public record ConfigWireSection<T>(
    PacketCodec<PacketByteBuf, T> codec,
    Function<HeistCraftConfig, T> reader,
    BiFunction<HeistCraftConfig, T, HeistCraftConfig> writer) {

  public void encode(final PacketByteBuf buf, final HeistCraftConfig config) {
    codec.encode(buf, reader.apply(config));
  }

  public HeistCraftConfig decode(final PacketByteBuf buf, final HeistCraftConfig base) {
    return writer.apply(base, codec.decode(buf));
  }
}
