package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PocketProgressPayload(int press, int needed) implements CustomPayload {

  public static final CustomPayload.Id<PocketProgressPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "pocket_progress"));

  public static final PacketCodec<PacketByteBuf, PocketProgressPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PocketProgressPayload::press,
          PacketCodecs.VAR_INT,
          PocketProgressPayload::needed,
          PocketProgressPayload::new);

  public static PocketProgressPayload ended(final int press) {
    return new PocketProgressPayload(press, 0);
  }

  public boolean over() {
    return needed <= 0;
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
