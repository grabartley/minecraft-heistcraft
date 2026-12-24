package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record HeistResultPayload(HeistResult result) implements CustomPayload {

  public static final CustomPayload.Id<HeistResultPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "heist_result"));

  public static final PacketCodec<RegistryByteBuf, HeistResultPayload> CODEC =
      PacketCodecs.registryCodec(HeistResult.CODEC)
          .xmap(HeistResultPayload::new, HeistResultPayload::result);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
