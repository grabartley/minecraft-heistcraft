package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

public final class VaultBells {

  private static final float BELL_VOLUME = 2.0f;

  private VaultBells() {}

  public static boolean isCut(final ServerWorld world, final BlockPos bell) {
    return bellSite(world, bell).filter(site -> site.run().cutBells().contains(bell)).isPresent();
  }

  public static Optional<BlockPos> bellOf(final VaultSite site, final BlockPos pull) {
    return site.fixtures(VaultFixture.BELL).stream()
        .min(Comparator.comparingDouble(bell -> bell.getSquaredDistance(pull)));
  }

  public static boolean isPullCut(final VaultSite site, final BlockPos pull) {
    return bellOf(site, pull).filter(site.run().cutBells()::contains).isPresent();
  }

  public static Optional<BlockPos> nearestUncutPull(
      final ServerWorld world, final VaultSite site, final BlockPos from) {
    return site.fixtures(VaultFixture.BELL_PULL).stream()
        .filter(
            pull ->
                world.isChunkLoaded(pull)
                    && world.getBlockState(pull).getBlock() instanceof BellPullBlock)
        .filter(pull -> bellOf(site, pull).isPresent() && !isPullCut(site, pull))
        .min(Comparator.comparingDouble(pull -> pull.getSquaredDistance(from)));
  }

  public static void matchPulls(final ServerWorld world, final VaultSite site) {
    for (final BlockPos pull : site.fixtures(VaultFixture.BELL_PULL)) {
      final BlockState state = world.isChunkLoaded(pull) ? world.getBlockState(pull) : null;
      if (state != null
          && state.getBlock() instanceof BellPullBlock
          && state.get(BellPullBlock.CUT) != isPullCut(site, pull)) {
        world.setBlockState(pull, state.with(BellPullBlock.CUT, isPullCut(site, pull)));
      }
    }
  }

  public static void rung(
      final ServerWorld world, final BlockPos bell, @Nullable final Entity ringer) {
    bellSite(world, bell)
        .ifPresent(
            site ->
                VaultHeat.raiseToBand(
                    world, site, HeatBand.ALARM, HeatSource.BELL_RUNG.by(ringer)));
  }

  public static void ringAll(final ServerWorld world, final VaultSite site) {
    for (final BlockPos pos : site.fixtures(VaultFixture.BELL)) {
      if (!site.run().cutBells().contains(pos)
          && world.isChunkLoaded(pos)
          && world.getBlockEntity(pos) instanceof BellBlockEntity bell) {
        bell.activate(Direction.NORTH);
        world.playSound(
            null, pos, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, BELL_VOLUME, 1.0f);
      }
    }
  }

  private static Optional<VaultSite> bellSite(final ServerWorld world, final BlockPos bell) {
    return VaultSites.of(world)
        .activeAt(bell)
        .filter(site -> site.fixtures(VaultFixture.BELL).contains(bell));
  }
}
