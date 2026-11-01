package com.grahambartley.moredoors.vault.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PaneBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;

final class VaultLightWell {

  private static final int DEPTH = 2;

  private VaultLightWell() {}

  static void cut(final StructureWorldAccess world, final BlockBox chunk, final BlockBox piece) {
    final BlockPos.Mutable pos = new BlockPos.Mutable();
    for (int x = Math.max(piece.getMinX(), chunk.getMinX());
        x <= Math.min(piece.getMaxX(), chunk.getMaxX());
        x++) {
      for (int z = Math.max(piece.getMinZ(), chunk.getMinZ());
          z <= Math.min(piece.getMaxZ(), chunk.getMaxZ());
          z++) {
        for (int y = piece.getMinY(); y <= piece.getMaxY(); y++) {
          if (isWindow(world.getBlockState(pos.set(x, y, z)))) {
            clearOutside(world, pos.toImmutable());
          }
        }
      }
    }
  }

  private static boolean isWindow(final BlockState state) {
    return state.getBlock() instanceof PaneBlock && !state.isOf(Blocks.IRON_BARS);
  }

  private static void clearOutside(final StructureWorldAccess world, final BlockPos window) {
    for (final Direction side : Direction.Type.HORIZONTAL) {
      if (isGround(world.getBlockState(window.offset(side)))) {
        for (int out = 1; out <= DEPTH; out++) {
          shaft(world, window.offset(side, out));
        }
      }
    }
  }

  private static void shaft(final StructureWorldAccess world, final BlockPos bottom) {
    final int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, bottom.getX(), bottom.getZ());
    final BlockPos.Mutable pos = bottom.mutableCopy();
    while (pos.getY() < top) {
      if (isGround(world.getBlockState(pos))) {
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
      }
      pos.move(Direction.UP);
    }
  }

  private static boolean isGround(final BlockState state) {
    return state.isIn(BlockTags.DIRT)
        || state.isIn(BlockTags.SAND)
        || state.isIn(BlockTags.BASE_STONE_OVERWORLD)
        || state.isOf(Blocks.GRAVEL)
        || state.isOf(Blocks.SNOW_BLOCK);
  }
}
