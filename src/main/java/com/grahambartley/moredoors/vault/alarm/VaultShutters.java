package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.vault.site.VaultExits;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultShutters {

  public static final int TICKS_PER_ROW = 2;

  private VaultShutters() {}

  public static void lower(final ServerWorld world, final VaultSite site) {
    move(world, site, true, Direction.UP);
  }

  public static void raise(final ServerWorld world, final VaultSite site) {
    move(world, site, false, Direction.DOWN);
  }

  private static void move(
      final ServerWorld world, final VaultSite site, final boolean shut, final Direction firstTo) {
    final VaultShutterBlock block = VaultAlarmBlocks.shutter();
    for (final BlockPos pos : site.fixtures(VaultFixture.SHUTTER)) {
      final BlockState state = world.getBlockState(pos);
      if (!state.isOf(block) || (shut && VaultExits.keptClear(site, pos))) {
        continue;
      }
      world.setBlockState(pos, state.with(VaultShutterBlock.SHUT, shut));
      world.scheduleBlockTick(pos, block, 1 + rowsToward(world, pos, firstTo) * TICKS_PER_ROW);
    }
  }

  private static int rowsToward(
      final ServerWorld world, final BlockPos pos, final Direction direction) {
    int rows = 0;
    BlockPos next = pos.offset(direction);
    while (world.getBlockState(next).isOf(VaultAlarmBlocks.shutter())) {
      rows++;
      next = next.offset(direction);
    }
    return rows;
  }
}
