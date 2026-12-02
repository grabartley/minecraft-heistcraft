package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class TreasuryChains {

  private static final int LINK_REACH = 1;
  private static final int FALL_EVERY = 5;
  private static final int SNAP_PARTICLES = 8;
  private static final float SNAP_VOLUME = 6.0f;
  private static final float SNAP_PITCH = 0.5f;

  private TreasuryChains() {}

  public static int count(final VaultSite site) {
    return site.fixtures(VaultFixture.CHAIN).size();
  }

  public static boolean cutNextIfDue(final ServerWorld world, final VaultSite site, final int due) {
    final List<BlockPos> chains = inCuttingOrder(site);
    final long cut = chains.stream().filter(chain -> linksOf(world, site, chain).isEmpty()).count();
    if (cut >= due) {
      return false;
    }
    for (final BlockPos chain : chains) {
      final List<BlockPos> links = linksOf(world, site, chain);
      if (!links.isEmpty()) {
        snap(world, site, links);
        return true;
      }
    }
    return false;
  }

  public static void cutAll(final ServerWorld world, final VaultSite site) {
    while (cutNextIfDue(world, site, count(site))) {
      continue;
    }
  }

  public static int standing(final ServerWorld world, final VaultSite site) {
    return (int)
        site.fixtures(VaultFixture.CHAIN).stream()
            .filter(chain -> !linksOf(world, site, chain).isEmpty())
            .count();
  }

  private static List<BlockPos> inCuttingOrder(final VaultSite site) {
    final BlockPos wayOut =
        site.wards().isEmpty()
            ? site.entrance()
            : VaultExits.wayOutOf(site, site.wards().getFirst());
    return site.fixtures(VaultFixture.CHAIN).stream()
        .sorted(
            Comparator.<BlockPos>comparingDouble(chain -> FillSweep.reach(chain, wayOut))
                .reversed()
                .thenComparingLong(BlockPos::asLong))
        .toList();
  }

  private static List<BlockPos> linksOf(
      final ServerWorld world, final VaultSite site, final BlockPos chain) {
    final BlockBox bounds = site.bounds();
    final List<BlockPos> links = new ArrayList<>();
    for (final BlockPos pos :
        BlockPos.iterate(
            chain.getX() - LINK_REACH,
            chain.getY(),
            chain.getZ() - LINK_REACH,
            chain.getX() + LINK_REACH,
            bounds.getMaxY(),
            chain.getZ() + LINK_REACH)) {
      if (world.getBlockState(pos).isIn(VaultBlocks.CHAIN_LINKS)) {
        links.add(pos.toImmutable());
      }
    }
    return links;
  }

  private static void snap(
      final ServerWorld world, final VaultSite site, final List<BlockPos> links) {
    int index = 0;
    for (final BlockPos pos : links) {
      final BlockState state = world.getBlockState(pos);
      FailsafeCells.of(world).addFloor(site.key(), pos, state);
      world.spawnParticles(
          new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
          pos.getX() + 0.5,
          pos.getY() + 0.5,
          pos.getZ() + 0.5,
          SNAP_PARTICLES,
          0.3,
          0.3,
          0.3,
          0.0);
      if (index++ % FALL_EVERY == 0) {
        final FallingBlockEntity falling = FallingBlockEntity.spawnFromBlock(world, pos, state);
        falling.dropItem = false;
        falling.setDestroyedOnLanding();
      } else {
        world.setBlockState(pos, Blocks.AIR.getDefaultState());
      }
    }
    final BlockPos first = links.getFirst();
    world.playSound(
        null,
        first,
        SoundEvents.ENTITY_WITHER_BREAK_BLOCK,
        SoundCategory.BLOCKS,
        SNAP_VOLUME,
        SNAP_PITCH);
    world.playSound(
        null, first, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.BLOCKS, SNAP_VOLUME, SNAP_PITCH);
  }
}
