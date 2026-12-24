package com.grahambartley.heistcraft.vault.site;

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
import net.minecraft.world.World;

public record SiteRecord(
    long site, RegistryKey<VaultType> type, Identifier dimension, BlockPos entrance) {

  public static final Codec<SiteRecord> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("site").forGetter(SiteRecord::site),
                      VaultTypes.KEY_CODEC.fieldOf("type").forGetter(SiteRecord::type),
                      Identifier.CODEC.fieldOf("dimension").forGetter(SiteRecord::dimension),
                      BlockPos.CODEC.fieldOf("entrance").forGetter(SiteRecord::entrance))
                  .apply(instance, SiteRecord::new));

  public static final PacketCodec<ByteBuf, SiteRecord> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_LONG,
          SiteRecord::site,
          VaultTypes.KEY_PACKET_CODEC,
          SiteRecord::type,
          Identifier.PACKET_CODEC,
          SiteRecord::dimension,
          BlockPos.PACKET_CODEC,
          SiteRecord::entrance,
          SiteRecord::new);

  public static SiteRecord of(final World world, final VaultSite site) {
    return new SiteRecord(
        site.key(), site.type(), world.getRegistryKey().getValue(), site.entrance());
  }

  public boolean names(final World world, final VaultSite found) {
    return site == found.key() && dimension.equals(world.getRegistryKey().getValue());
  }
}
