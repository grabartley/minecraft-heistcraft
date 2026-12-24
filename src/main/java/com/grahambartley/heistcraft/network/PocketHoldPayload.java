package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PocketHoldPayload(int target) implements CustomPayload {

  public static final int NOBODY = -1;

  public static final CustomPayload.Id<PocketHoldPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "pocket_hold"));

  public static final PacketCodec<PacketByteBuf, PocketHoldPayload> CODEC =
      PacketCodecs.VAR_INT
          .<PacketByteBuf>cast()
          .xmap(PocketHoldPayload::new, PocketHoldPayload::target);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
