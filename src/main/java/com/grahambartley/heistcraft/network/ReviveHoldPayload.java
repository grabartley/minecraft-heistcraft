package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ReviveHoldPayload(int target) implements CustomPayload {

  public static final int NOBODY = -1;

  public static final CustomPayload.Id<ReviveHoldPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "revive_hold"));

  public static final PacketCodec<PacketByteBuf, ReviveHoldPayload> CODEC =
      PacketCodecs.VAR_INT
          .<PacketByteBuf>cast()
          .xmap(ReviveHoldPayload::new, ReviveHoldPayload::target);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
