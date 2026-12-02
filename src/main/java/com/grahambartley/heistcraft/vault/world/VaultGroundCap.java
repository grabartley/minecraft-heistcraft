package com.grahambartley.heistcraft.vault.world;

import java.util.List;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;

public final class VaultGroundCap {

  private static final int READY_NEIGHBOUR = 16;

  private VaultGroundCap() {}

  public static void lay(
      final StructureWorldAccess world,
      final BlockBox chunk,
      final BlockBox room,
      final int cover,
      final List<BlockBox> pieces) {
    final BlockBox footprint = VaultCover.footprint(room);
    final BlockBox readable = chunk.expand(READY_NEIGHBOUR, 0, READY_NEIGHBOUR);
    final int top = VaultCover.top(room, cover);
    final int minX = Math.max(footprint.getMinX(), chunk.getMinX());
    final int maxX = Math.min(footprint.getMaxX(), chunk.getMaxX());
    final int minZ = Math.max(footprint.getMinZ(), chunk.getMinZ());
    final int maxZ = Math.min(footprint.getMaxZ(), chunk.getMaxZ());
    for (int x = minX; x <= maxX; x++) {
      for (int z = minZ; z <= maxZ; z++) {
        final BlockState surface = surfaceNear(world, footprint, readable, pieces, x, z);
        fill(world, room, pieces, surface, new BlockPos(x, top, z));
      }
    }
  }

  private static boolean isInAnotherPiece(
      final BlockBox room, final List<BlockBox> pieces, final BlockPos pos) {
    return pieces.stream().anyMatch(box -> !box.equals(room) && box.contains(pos));
  }

  private static BlockState surfaceNear(
      final StructureWorldAccess world,
      final BlockBox footprint,
      final BlockBox readable,
      final List<BlockBox> pieces,
      final int x,
      final int z) {
    return VaultCover.columnsBeside(footprint, readable, x, z).stream()
        .map(column -> surfaceOf(world, column, footprint, pieces))
        .filter(Objects::nonNull)
        .findFirst()
        .orElse(Blocks.DIRT.getDefaultState());
  }

  private static BlockState surfaceOf(
      final StructureWorldAccess world,
      final BlockPos column,
      final BlockBox footprint,
      final List<BlockBox> pieces) {
    final int y = world.getTopY(Heightmap.Type.OCEAN_FLOOR, column.getX(), column.getZ()) - 1;
    final BlockPos at = column.withY(y);
    final BlockState found = world.getBlockState(at);
    return found.isOpaqueFullCube(world, at) && !isInAnotherPiece(footprint, pieces, at)
        ? found
        : null;
  }

  private static void fill(
      final StructureWorldAccess world,
      final BlockBox room,
      final List<BlockBox> pieces,
      final BlockState surface,
      final BlockPos start) {
    final int lowest = VaultFill.lowest(world.getBottomY(), start.getY());
    final BlockPos.Mutable pos = start.mutableCopy();
    while (pos.getY() > lowest && VaultFill.canFill(world.getBlockState(pos))) {
      if (!isInAnotherPiece(room, pieces, pos)) {
        world.setBlockState(
            pos, pos.getY() == start.getY() ? surface : Blocks.DIRT.getDefaultState(), 2);
      }
      pos.move(Direction.DOWN);
    }
  }
}
