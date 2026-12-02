package com.grahambartley.heistcraft.menu;

import com.grahambartley.heistcraft.lock.LockMetal;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record LockpickingScreenData(LockMetal metal, float strain) {

  public static final PacketCodec<RegistryByteBuf, LockpickingScreenData> CODEC =
      PacketCodec.tuple(
          LockMetal.PACKET_CODEC,
          LockpickingScreenData::metal,
          PacketCodecs.FLOAT,
          LockpickingScreenData::strain,
          LockpickingScreenData::new);

  public LockpickingScreenData {
    if (metal == null) {
      throw new IllegalArgumentException("A lockpicking screen belongs to a metal");
    }
    strain = Math.clamp(strain, 0.0f, 1.0f);
  }
}
