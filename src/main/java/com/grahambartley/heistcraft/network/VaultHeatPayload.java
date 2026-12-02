package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.heat.CleanRun;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.Optional;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record VaultHeatPayload(
    boolean inside,
    int heat,
    HeatBand band,
    int stirring,
    int alarm,
    int failsafe,
    CleanRun cleanRun,
    Optional<HeatSource> source,
    int rise)
    implements CustomPayload {

  public static final CustomPayload.Id<VaultHeatPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "vault_heat"));

  public static final VaultHeatPayload OUTSIDE =
      new VaultHeatPayload(false, 0, HeatBand.QUIET, 0, 0, 0, CleanRun.ON, Optional.empty(), 0);

  public static final PacketCodec<PacketByteBuf, VaultHeatPayload> CODEC =
      PacketCodec.of(VaultHeatPayload::write, VaultHeatPayload::read);

  private void write(final PacketByteBuf buf) {
    buf.writeBoolean(inside);
    buf.writeVarInt(heat);
    buf.writeEnumConstant(band);
    buf.writeVarInt(stirring);
    buf.writeVarInt(alarm);
    buf.writeVarInt(failsafe);
    buf.writeEnumConstant(cleanRun);
    buf.writeOptional(source, PacketByteBuf::writeEnumConstant);
    buf.writeVarInt(rise);
  }

  private static VaultHeatPayload read(final PacketByteBuf buf) {
    return new VaultHeatPayload(
        buf.readBoolean(),
        buf.readVarInt(),
        buf.readEnumConstant(HeatBand.class),
        buf.readVarInt(),
        buf.readVarInt(),
        buf.readVarInt(),
        buf.readEnumConstant(CleanRun.class),
        buf.readOptional(reader -> reader.readEnumConstant(HeatSource.class)),
        buf.readVarInt());
  }

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
