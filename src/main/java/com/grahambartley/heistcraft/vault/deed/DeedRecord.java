package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record DeedRecord(
    long site, RegistryKey<VaultType> type, Identifier dimension, BlockPos entrance) {

  public static final Codec<DeedRecord> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("site").forGetter(DeedRecord::site),
                      VaultTypes.KEY_CODEC.fieldOf("type").forGetter(DeedRecord::type),
                      Identifier.CODEC.fieldOf("dimension").forGetter(DeedRecord::dimension),
                      BlockPos.CODEC.fieldOf("entrance").forGetter(DeedRecord::entrance))
                  .apply(instance, DeedRecord::new));

  public static final PacketCodec<ByteBuf, DeedRecord> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_LONG,
          DeedRecord::site,
          VaultTypes.KEY_PACKET_CODEC,
          DeedRecord::type,
          Identifier.PACKET_CODEC,
          DeedRecord::dimension,
          BlockPos.PACKET_CODEC,
          DeedRecord::entrance,
          DeedRecord::new);
}
