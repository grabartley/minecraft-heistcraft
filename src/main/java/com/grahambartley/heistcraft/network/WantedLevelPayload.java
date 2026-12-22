package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record WantedLevelPayload(int level) implements CustomPayload {

  public static final CustomPayload.Id<WantedLevelPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "wanted_level"));

  public static final PacketCodec<PacketByteBuf, WantedLevelPayload> CODEC =
      PacketCodecs.VAR_INT
          .<PacketByteBuf>cast()
          .xmap(WantedLevelPayload::new, WantedLevelPayload::level);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
