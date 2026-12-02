package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class ShaftCage {

  private static final float SLAM_PITCH = 0.6f;

  private ShaftCage() {}

  public static void drop(final ServerWorld world, final VaultSite site) {
    final List<BlockPos> bars = site.fixtures(VaultFixture.CAGE);
    for (final BlockPos pos : bars) {
      if (world.getBlockState(pos).isAir() && !VaultExits.keptClear(site, pos)) {
        world.setBlockState(pos, VaultAlarmBlocks.cage().getDefaultState());
      }
    }
    if (!bars.isEmpty()) {
      SoundPlayer.shared()
          .atBlock(
              world,
              bars.getFirst(),
              SoundCue.block(SoundEvents.BLOCK_IRON_DOOR_CLOSE, 1.0f, SLAM_PITCH));
    }
  }

  public static void liftIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    for (final BlockPos pos : site.fixturesIn(VaultFixture.CAGE, chunk)) {
      if (world.getBlockState(pos).isOf(VaultAlarmBlocks.cage())) {
        world.setBlockState(pos, Blocks.AIR.getDefaultState());
      }
    }
  }
}
