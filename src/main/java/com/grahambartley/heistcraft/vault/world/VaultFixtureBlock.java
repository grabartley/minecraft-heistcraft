package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public interface VaultFixtureBlock {

  VaultFixture fixture();

  default VaultFixture fixture(final BlockState state) {
    return fixture();
  }

  default void found(
      final ServerWorld world, final VaultSite site, final BlockPos pos, final BlockState state) {}
}
