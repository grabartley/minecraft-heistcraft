package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;

public final class VaultShutters {

  public static final int TICKS_PER_ROW = 2;

  private VaultShutters() {}

  public static void lower(final ServerWorld world, final VaultSite site) {
    site.fixtures(VaultFixture.SHUTTER).forEach(pos -> move(world, site, pos, true, Direction.UP));
  }

  public static void raiseIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    site.fixturesIn(VaultFixture.SHUTTER, chunk)
        .forEach(pos -> move(world, site, pos, false, Direction.DOWN));
  }

  private static void move(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos pos,
      final boolean shut,
      final Direction firstTo) {
    final VaultShutterBlock block = VaultAlarmBlocks.shutter();
    final BlockState state = world.getBlockState(pos);
    if (state.isOf(block) && !(shut && VaultExits.keptClear(site, pos))) {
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
