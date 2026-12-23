package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.jam.JamEvents;
import com.grahambartley.heistcraft.jam.JamField;
import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultLamps {

  private VaultLamps() {}

  public static void register() {
    JamEvents.CHANGED.register(VaultLamps::darken);
  }

  private static void darken(final ServerWorld world, final JamField field) {
    BlockPos.stream(field.box())
        .filter(field::covers)
        .filter(world::isChunkLoaded)
        .forEach(
            pos -> {
              final BlockState state = world.getBlockState(pos);
              if (state.getBlock() instanceof VaultLampBlock) {
                world.setBlockState(
                    pos,
                    state.with(VaultLampBlock.DARK, RedstoneJams.jammed(world, pos)),
                    Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
              }
            });
  }

  public static void show(final ServerWorld world, final VaultSite site, final HeatBand band) {
    for (final BlockPos pos : site.fixtures(VaultFixture.LAMP)) {
      if (world.isChunkLoaded(pos)) {
        show(world, pos, band);
      }
    }
  }

  public static void beat(final ServerWorld world, final VaultSite site, final boolean dimmed) {
    for (final BlockPos pos : site.fixtures(VaultFixture.LAMP)) {
      final BlockState state = world.isChunkLoaded(pos) ? world.getBlockState(pos) : null;
      if (state != null
          && state.getBlock() instanceof VaultLampBlock
          && state.get(VaultLampBlock.DIMMED) != dimmed) {
        world.setBlockState(
            pos,
            state.with(VaultLampBlock.DIMMED, dimmed),
            Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
      }
    }
  }

  public static Optional<BlockPos> nearest(final Collection<BlockPos> lamps, final BlockPos from) {
    return lamps.stream().min(Comparator.comparingDouble(lamp -> lamp.getSquaredDistance(from)));
  }

  public static void showIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    site.fixturesIn(VaultFixture.LAMP, chunk).forEach(pos -> show(world, pos, site.run().band()));
  }

  private static void show(final ServerWorld world, final BlockPos pos, final HeatBand band) {
    final BlockState state = world.getBlockState(pos);
    if (state.getBlock() instanceof VaultLampBlock && state.get(VaultLampBlock.BAND) != band) {
      world.setBlockState(
          pos,
          state.with(VaultLampBlock.BAND, band).with(VaultLampBlock.DIMMED, false),
          Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
    }
  }
}
