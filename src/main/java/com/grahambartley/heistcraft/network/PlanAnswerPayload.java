package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.plan.board.PlanRefusal;
import java.util.Optional;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PlanAnswerPayload(Optional<PlanRefusal> refusal) implements CustomPayload {

  public static final CustomPayload.Id<PlanAnswerPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "plan_answer"));

  public static final PacketCodec<RegistryByteBuf, PlanAnswerPayload> CODEC =
      PacketCodecs.optional(
              PacketCodecs.indexed(index -> PlanRefusal.values()[index], PlanRefusal::ordinal))
          .xmap(PlanAnswerPayload::new, PlanAnswerPayload::refusal)
          .cast();

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
