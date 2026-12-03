package com.grahambartley.heistcraft.vault.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;

public final class VaultLightWell {

  static final int DEPTH = 2;

  private VaultLightWell() {}

  public static void cut(
      final StructureWorldAccess world,
      final BlockBox chunk,
      final List<BlockPos> windows,
      final List<BlockBox> pieces) {
    for (final BlockPos window : windows) {
      for (final BlockPos bottom : shafts(window, pieces)) {
        if (chunk.intersectsXZ(bottom.getX(), bottom.getZ(), bottom.getX(), bottom.getZ())) {
          shaft(world, bottom);
        }
      }
    }
  }

  static List<BlockPos> shafts(final BlockPos window, final List<BlockBox> pieces) {
    final List<BlockPos> bottoms = new ArrayList<>();
    for (final Direction side : Direction.Type.HORIZONTAL) {
      final BlockPos beside = window.offset(side);
      if (pieces.stream().noneMatch(box -> box.contains(beside))) {
        for (int out = 1; out <= DEPTH; out++) {
          bottoms.add(window.offset(side, out));
        }
      }
    }
    return bottoms;
  }

  private static void shaft(final StructureWorldAccess world, final BlockPos bottom) {
    final int top = world.getTopY(Heightmap.Type.WORLD_SURFACE, bottom.getX(), bottom.getZ());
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
