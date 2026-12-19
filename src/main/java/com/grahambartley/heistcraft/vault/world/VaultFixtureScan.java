package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.seal.SealedDoorSeedBlock;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.SideDoorSeedBlock;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.heistcraft.vault.seal.VaultMarkerBlock;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.block.BellBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

final class VaultFixtureScan {

  private static final int SECTION_SIZE = 16;

  private VaultFixtureScan() {}

  static void scan(
      final ServerWorld world,
      final WorldChunk chunk,
      final VaultSites sites,
      final VaultSite site) {
    scan(world, chunk, sites, site, site.bounds());
  }

  static void scan(
      final ServerWorld world,
      final WorldChunk chunk,
      final VaultSites sites,
      final VaultSite site,
      final BlockBox within) {
    final ChunkSection[] sections = chunk.getSectionArray();
    final ChunkPos pos = chunk.getPos();
    for (int index = 0; index < sections.length; index++) {
      final ChunkSection section = sections[index];
      if (section.isEmpty() || !section.hasAny(state -> state.isIn(VaultBlocks.FIXTURES))) {
        continue;
      }
      final int baseY = ChunkSectionPos.getBlockCoord(chunk.sectionIndexToCoord(index));
      for (int y = 0; y < SECTION_SIZE; y++) {
        for (int z = 0; z < SECTION_SIZE; z++) {
          for (int x = 0; x < SECTION_SIZE; x++) {
            final BlockState state = section.getBlockState(x, y, z);
            final BlockPos cell = new BlockPos(pos.getStartX() + x, baseY + y, pos.getStartZ() + z);
            if (state.isIn(VaultBlocks.FIXTURES) && site.contains(cell) && within.contains(cell)) {
              fixture(world, sites, site.key(), cell, state);
            }
          }
        }
      }
    }
  }

  private static void fixture(
      final ServerWorld world,
      final VaultSites sites,
      final long key,
      final BlockPos pos,
      final BlockState state) {
    if (state.getBlock() instanceof SealedDoorSeedBlock) {
      if (isRetired(sites, key)) {
        clear(world, pos);
      } else {
        final BlockPos door = SealedDoors.grow(world, pos, state).origin();
        sites.update(key, site -> site.withFixture(VaultFixture.SEALED_DOOR, door));
      }
    } else if (state.getBlock() instanceof VaultMarkerBlock) {
      final VaultFixture kind = state.get(VaultMarkerBlock.KIND);
      clear(world, pos);
      final VaultSite marked =
          sites.update(
              key,
              site ->
                  kind == VaultFixture.ENTRANCE
                      ? site.withEntrance(pos)
                      : site.withFixture(kind, pos));
      VaultEvents.FIXTURE_FOUND.invoker().onFixtureFound(world, marked, kind, pos);
    } else if (state.getBlock() instanceof SideDoorSeedBlock) {
      if (isRetired(sites, key)) {
        clear(world, pos);
      } else {
        SealedDoors.growSideDoor(world, pos, state);
      }
    } else if (state.isOf(Blocks.SCULK_CATALYST)) {
      sites.update(key, site -> site.withFixture(VaultFixture.CATALYST, pos));
    } else if (state.getBlock() instanceof BellBlock) {
      sites.update(key, site -> site.withFixture(VaultFixture.BELL, pos));
    } else if (state.getBlock() instanceof VaultFixtureBlock block) {
      final VaultSite site =
          sites.update(key, found -> found.withFixture(block.fixture(state), pos));
      block.found(world, site, pos, state);
    }
  }

  private static boolean isRetired(final VaultSites sites, final long key) {
    return sites.byKey(key).map(site -> site.run().retired()).orElse(true);
  }

  private static void clear(final ServerWorld world, final BlockPos pos) {
    world.setBlockState(
        pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
  }
}
