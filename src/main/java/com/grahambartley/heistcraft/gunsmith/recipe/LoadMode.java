package com.grahambartley.heistcraft.gunsmith.recipe;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;

public enum LoadMode implements StringIdentifiable {
  PISTOL("pistol"),
  RIFLE("rifle");

  public static final Codec<LoadMode> CODEC = StringIdentifiable.createCodec(LoadMode::values);
  public static final PacketCodec<ByteBuf, LoadMode> PACKET_CODEC =
      PacketCodecs.VAR_INT.xmap(LoadMode::byIndex, LoadMode::ordinal);

  private final String name;

  LoadMode(final String name) {
    this.name = name;
  }

  @Override
  public String asString() {
    return name;
  }

  public LoadMode toggled() {
    return this == PISTOL ? RIFLE : PISTOL;
  }

  public static LoadMode byIndex(final int index) {
    final LoadMode[] modes = values();
    return index >= 0 && index < modes.length ? modes[index] : PISTOL;
  }
}
