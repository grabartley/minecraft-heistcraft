package com.grahambartley.moredoors.vault.world;

import com.grahambartley.moredoors.vault.site.VaultFixture;
import net.minecraft.block.BlockState;

public interface VaultFixtureBlock {

  VaultFixture fixture();

  default VaultFixture fixture(final BlockState state) {
    return fixture();
  }
}
