package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.crew.PlanChoices;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record PlanCommitPayload(BlockPos board, PlanChoices choices) implements CustomPayload {

  public static final CustomPayload.Id<PlanCommitPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "plan_commit"));

  public static final PacketCodec<RegistryByteBuf, PlanCommitPayload> CODEC =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          PlanCommitPayload::board,
          PacketCodecs.registryCodec(PlanChoices.CODEC),
          PlanCommitPayload::choices,
          PlanCommitPayload::new);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
