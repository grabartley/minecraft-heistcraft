package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record DownedPayload(int left, int total, int revived, String other)
    implements CustomPayload {

  public static final CustomPayload.Id<DownedPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "downed"));

  public static final DownedPayload NONE = new DownedPayload(0, 0, 0, "");

  public static final PacketCodec<PacketByteBuf, DownedPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          DownedPayload::left,
          PacketCodecs.VAR_INT,
          DownedPayload::total,
          PacketCodecs.VAR_INT,
          DownedPayload::revived,
          PacketCodecs.STRING,
          DownedPayload::other,
          DownedPayload::new);

  public boolean down() {
    return total > 0;
  }

  public boolean reviving() {
    return !other.isEmpty();
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
