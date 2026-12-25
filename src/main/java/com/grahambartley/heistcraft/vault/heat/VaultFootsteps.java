package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.fence.FenceSoftFooting;
import com.grahambartley.heistcraft.passive.GhostPassives;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;

public final class VaultFootsteps {

  private static final int TICKS_PER_SECOND = 20;
  private static final int FURNACE_MASK_REACH = 6;
  private static final int FURNACE_MASK_RISE = 2;

  private VaultFootsteps() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(VaultFootsteps::tick);
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % TICKS_PER_SECOND != 0) {
      return;
    }
    for (final ServerPlayerEntity player : world.getPlayers()) {
      listen(world, player);
    }
  }

  static void listen(final ServerWorld world, final ServerPlayerEntity player) {
    if (VaultWards.isExempt(player)) {
      return;
    }
    final BlockPos feet = player.getBlockPos();
    VaultSites.of(world)
        .at(feet)
        .filter(
            site ->
                LoudMovement.isLoud(
                    player.isSprinting(),
                    player.isOnGround(),
                    world.getBlockState(feet.down()).isIn(BlockTags.DAMPENS_VIBRATIONS)
                        || FenceSoftFooting.walksSoftly(player),
                    isMasked(world, site, feet)))
        .ifPresent(
            site ->
                VaultHeat.addAmount(
                    world,
                    feet,
                    HeatSource.LOUD_MOVEMENT.by(player),
                    HeatRules.inSecond(
                        HeatSource.LOUD_MOVEMENT.heat(),
                        GhostPassives.sprintHeatLeft(player),
                        world.getTime() / TICKS_PER_SECOND)));
  }

  private static boolean isMasked(
      final ServerWorld world, final VaultSite site, final BlockPos feet) {
    if (!VaultTypes.of(world, site.type()).furnacesMaskFootsteps()) {
      return false;
    }
    for (final BlockPos pos :
        BlockPos.iterate(
            feet.add(-FURNACE_MASK_REACH, -FURNACE_MASK_RISE, -FURNACE_MASK_REACH),
            feet.add(FURNACE_MASK_REACH, FURNACE_MASK_RISE, FURNACE_MASK_REACH))) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof AbstractFurnaceBlock && state.get(Properties.LIT)) {
        return true;
      }
    }
    return false;
  }
}
