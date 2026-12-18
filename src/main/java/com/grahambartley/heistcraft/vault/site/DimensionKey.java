package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public record DimensionKey(RegistryKey<World> dimension, long key) {

  public static final Codec<DimensionKey> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      World.CODEC.fieldOf("dimension").forGetter(DimensionKey::dimension),
                      Codec.LONG.fieldOf("key").forGetter(DimensionKey::key))
                  .apply(instance, DimensionKey::new));

  public static DimensionKey of(final ServerWorld world, final VaultSite site) {
    return new DimensionKey(world.getRegistryKey(), site.key());
  }
}
