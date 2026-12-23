package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PlanSheetPayload(PlanSheet sheet) implements CustomPayload {

  public static final CustomPayload.Id<PlanSheetPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "plan_sheet"));

  public static final PacketCodec<RegistryByteBuf, PlanSheetPayload> CODEC =
      PacketCodecs.registryCodec(PlanSheet.CODEC)
          .xmap(PlanSheetPayload::new, PlanSheetPayload::sheet);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
