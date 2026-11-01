package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.vault.heat.HeatBand;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record VaultBandPayload(HeatBand band) implements CustomPayload {

  public static final CustomPayload.Id<VaultBandPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "vault_band"));

  private static final HeatBand[] BANDS = HeatBand.values();

  public static final PacketCodec<RegistryByteBuf, VaultBandPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT.xmap(index -> BANDS[index], HeatBand::ordinal),
          VaultBandPayload::band,
          VaultBandPayload::new);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
