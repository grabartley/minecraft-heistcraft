package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;

public record ConfigWireSection<T>(
    PacketCodec<PacketByteBuf, T> codec,
    Function<MoreDoorsConfig, T> reader,
    BiFunction<MoreDoorsConfig, T, MoreDoorsConfig> writer) {

  public void encode(final PacketByteBuf buf, final MoreDoorsConfig config) {
    codec.encode(buf, reader.apply(config));
  }

  public MoreDoorsConfig decode(final PacketByteBuf buf, final MoreDoorsConfig base) {
    return writer.apply(base, codec.decode(buf));
  }
}
