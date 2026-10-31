package com.grahambartley.moredoors.menu;

import com.grahambartley.moredoors.lock.LockMetal;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;

public record LockpickingScreenData(LockMetal metal) {

  public static final PacketCodec<RegistryByteBuf, LockpickingScreenData> CODEC =
      PacketCodec.tuple(
          LockMetal.PACKET_CODEC, LockpickingScreenData::metal, LockpickingScreenData::new);

  public LockpickingScreenData {
    if (metal == null) {
      throw new IllegalArgumentException("A lockpicking screen belongs to a metal");
    }
  }
}
