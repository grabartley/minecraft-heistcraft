package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class FluidRise {

  private static final int SOURCE_EVERY_SECONDS = 3;
  private static final long TICKS_PER_SECOND = 20L;

  private final Block fluid;
  private final TagKey<Fluid> tag;
  private final double stripWidth;
  private final int layerSeconds;
  private final boolean clearsWayOut;

  private FluidRise(
      final Block fluid,
      final TagKey<Fluid> tag,
      final double stripWidth,
      final int layerSeconds,
      final boolean clearsWayOut) {
    this.fluid = fluid;
    this.tag = tag;
    this.stripWidth = stripWidth;
    this.layerSeconds = layerSeconds;
    this.clearsWayOut = clearsWayOut;
  }

  public static FluidRise water() {
    return new FluidRise(Blocks.WATER, FluidTags.WATER, 2.0, 4, false);
  }

  public static FluidRise lava() {
    return new FluidRise(Blocks.LAVA, FluidTags.LAVA, 1.0, 6, true);
  }

  public void rise(
      final ServerWorld world,
      final VaultSite site,
      final List<BlockBox> wards,
      final long elapsedTicks) {
    if (wards.isEmpty()) {
      return;
    }
    rememberWhatStood(world, site);
    openSources(world, site, elapsedTicks / TICKS_PER_SECOND);
    final int bottom = wards.stream().mapToInt(BlockBox::getMinY).min().orElseThrow();
    final int top = wards.stream().mapToInt(BlockBox::getMaxY).max().orElseThrow();
    int stage = site.run().failsafeStage();
    long seconds = site.run().failsafeProgress();
    List<BlockPos> cells = fillable(world, site, wards, bottom + stage);
    while (cells.isEmpty() && seconds == 0L && bottom + stage < top) {
      stage++;
      cells = fillable(world, site, wards, bottom + stage);
    }
    if (cells.isEmpty()) {
      if (seconds >= layerSeconds - 1L && bottom + stage < top) {
        stage++;
        seconds = 0L;
      } else {
        seconds++;
      }
    } else {
      final BlockPos wayOut = VaultExits.wayOutOf(site, wards.getFirst());
      FillSweep.farStrip(cells, wayOut, stripWidth).forEach(cell -> fill(world, cell));
      seconds++;
    }
    final int reachedStage = stage;
    final long reachedSeconds = seconds;
    VaultSites.of(world)
        .updateRun(
            site.key(),
            run -> run.withFailsafe(run.failsafeAtTick(), reachedStage, reachedSeconds));
  }

  public void drainIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    FailsafeCells.of(world)
        .rememberedFluids(site.key())
        .ifPresent(
            standing -> {
              for (final BlockBox ward : site.wards()) {
                clipped(ward, chunk)
                    .ifPresent(part -> drain(world, fluidCells(world, part), standing));
              }
            });
  }

  private static void drain(
      final ServerWorld world, final List<BlockPos> found, final Set<BlockPos> standing) {
    for (final BlockPos pos : found) {
      if (!standing.contains(pos)) {
        world.setBlockState(pos, emptied(world.getBlockState(pos)));
      }
    }
  }

  private static BlockState emptied(final BlockState state) {
    return state.contains(Properties.WATERLOGGED)
        ? state.with(Properties.WATERLOGGED, false)
        : Blocks.AIR.getDefaultState();
  }

  private static Optional<BlockBox> clipped(final BlockBox ward, final ChunkPos chunk) {
    final BlockBox column =
        new BlockBox(
            chunk.getStartX(),
            ward.getMinY(),
            chunk.getStartZ(),
            chunk.getEndX(),
            ward.getMaxY(),
            chunk.getEndZ());
    return ward.intersects(column)
        ? Optional.of(
            new BlockBox(
                Math.max(ward.getMinX(), column.getMinX()),
                ward.getMinY(),
                Math.max(ward.getMinZ(), column.getMinZ()),
                Math.min(ward.getMaxX(), column.getMaxX()),
                ward.getMaxY(),
                Math.min(ward.getMaxZ(), column.getMaxZ())))
        : Optional.empty();
  }

  private void rememberWhatStood(final ServerWorld world, final VaultSite site) {
    final FailsafeCells cells = FailsafeCells.of(world);
    if (!cells.remembersFluids(site.key())) {
      final List<BlockPos> standing = new ArrayList<>();
      site.wards().forEach(ward -> standing.addAll(fluidCells(world, ward)));
      cells.rememberFluids(site.key(), standing);
    }
  }

  private List<BlockPos> fluidCells(final ServerWorld world, final BlockBox box) {
    final List<BlockPos> found = new ArrayList<>();
    for (final BlockPos pos :
        BlockPos.iterate(
            box.getMinX(),
            box.getMinY(),
            box.getMinZ(),
            box.getMaxX(),
            box.getMaxY(),
            box.getMaxZ())) {
      if (holdsFluid(world.getBlockState(pos))) {
        found.add(pos.toImmutable());
      }
    }
    return found;
  }

  private boolean holdsFluid(final BlockState state) {
    return state.isOf(fluid)
        || (fluid == Blocks.WATER
            && state.contains(Properties.WATERLOGGED)
            && state.get(Properties.WATERLOGGED));
  }

  private void openSources(final ServerWorld world, final VaultSite site, final long seconds) {
    final BlockPos wayOut = site.wards().isEmpty() ? site.entrance() : wayOutOfFirst(site);
    final List<BlockPos> sources =
        site.fixtures(VaultFixture.FLUID_SOURCE).stream()
            .filter(site::warded)
            .sorted(
                Comparator.<BlockPos>comparingDouble(cell -> FillSweep.reach(cell, wayOut))
                    .reversed())
            .toList();
    final long open = Math.min(sources.size(), 1L + seconds / SOURCE_EVERY_SECONDS);
    for (int index = 0; index < open; index++) {
      fill(world, sources.get(index));
    }
  }

  private static BlockPos wayOutOfFirst(final VaultSite site) {
    return VaultExits.wayOutOf(site, site.wards().getFirst());
  }

  private List<BlockPos> fillable(
      final ServerWorld world, final VaultSite site, final List<BlockBox> wards, final int y) {
    final List<BlockPos> cells = new ArrayList<>();
    for (final BlockBox ward : wards) {
      if (y < ward.getMinY() || y > ward.getMaxY()) {
        continue;
      }
      for (final BlockPos pos :
          BlockPos.iterate(ward.getMinX(), y, ward.getMinZ(), ward.getMaxX(), y, ward.getMaxZ())) {
        if (isOpen(world.getBlockState(pos))
            && !(clearsWayOut && VaultExits.keptClear(site, pos))) {
          cells.add(pos.toImmutable());
        }
      }
    }
    return cells;
  }

  private boolean isOpen(final BlockState state) {
    final FluidState fluidState = state.getFluidState();
    return state.isAir() || (fluidState.isIn(tag) && !fluidState.isStill());
  }

  private void fill(final ServerWorld world, final BlockPos pos) {
    if (isOpen(world.getBlockState(pos))) {
      world.setBlockState(pos, fluid.getDefaultState());
    }
  }
}
