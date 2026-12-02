package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoxAtOrigin {

  private BoxAtOrigin() {}

  public static Optional<VaultSite> siteOf(final LootContext context) {
    final ServerWorld world = context.getWorld();
    return VaultSites.of(world).at(pos(context));
  }

  public static boolean isTopPrize(final LootContext context) {
    final BlockState state = context.getWorld().getBlockState(pos(context));
    return state.isOf(DepositBoxes.block())
        && state.get(DepositBoxBlock.KIND) == DepositBoxKind.TOP;
  }

  private static BlockPos pos(final LootContext context) {
    return BlockPos.ofFloored(context.get(LootContextParameters.ORIGIN));
  }
}
