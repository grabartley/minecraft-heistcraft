package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.vault.seal.SealedVaultDoorBlock;
import com.grahambartley.heistcraft.vault.seal.ShellBlock;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;

public final class ExplosiveBlockRule extends ExplosionBehavior {

  private final VaultSites sites;
  private final GunConfig guns;

  public ExplosiveBlockRule(final VaultSites sites, final GunConfig guns) {
    this.sites = sites;
    this.guns = guns;
  }

  @Override
  public boolean canDestroyBlock(
      final Explosion explosion,
      final BlockView world,
      final BlockPos pos,
      final BlockState state,
      final float power) {
    return !vaultProof(state)
        && guns.explosivesBreak(sites.warded(pos))
        && super.canDestroyBlock(explosion, world, pos, state, power);
  }

  public static boolean vaultProof(final BlockState state) {
    return state.getBlock() instanceof ShellBlock
        || state.getBlock() instanceof SealedVaultDoorBlock;
  }
}
