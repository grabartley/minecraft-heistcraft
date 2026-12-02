package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.function.IntFunction;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.function.ValueLists;

public record VaultBandPayload(HeatBand band) implements CustomPayload {

  public static final CustomPayload.Id<VaultBandPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "vault_band"));

  private static final IntFunction<HeatBand> BAND_BY_INDEX =
      ValueLists.createIdToValueFunction(
          HeatBand::ordinal, HeatBand.values(), ValueLists.OutOfBoundsHandling.ZERO);

  public static final PacketCodec<RegistryByteBuf, VaultBandPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.indexed(BAND_BY_INDEX, HeatBand::ordinal),
          VaultBandPayload::band,
          VaultBandPayload::new);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
