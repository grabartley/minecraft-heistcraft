package com.grahambartley.heistcraft.vault.site;

import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public record DimensionKey(RegistryKey<World> dimension, long key) {

  public static DimensionKey of(final ServerWorld world, final VaultSite site) {
    return new DimensionKey(world.getRegistryKey(), site.key());
  }
}
