package com.grahambartley.moredoors.vault.world;

import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;

final class VaultGroundCap {

  private static final int SEARCH_AWAY = 3;

  private VaultGroundCap() {}

  static void lay(
      final StructureWorldAccess world,
      final BlockBox chunk,
      final BlockBox room,
      final int cover,
      final List<StructurePiece> pieces) {
    final BlockBox footprint = VaultCover.footprint(room);
    final int top = VaultCover.top(room, cover);
    final int minX = Math.max(footprint.getMinX(), chunk.getMinX());
    final int maxX = Math.min(footprint.getMaxX(), chunk.getMaxX());
    final int minZ = Math.max(footprint.getMinZ(), chunk.getMinZ());
    final int maxZ = Math.min(footprint.getMaxZ(), chunk.getMaxZ());
    for (int x = minX; x <= maxX; x++) {
      for (int z = minZ; z <= maxZ; z++) {
        fill(world, room, pieces, x, z, top);
      }
    }
  }

  private static boolean isOverRoom(final BlockBox room, final int x, final int z) {
    return x >= room.getMinX() && x <= room.getMaxX() && z >= room.getMinZ() && z <= room.getMaxZ();
  }

  private static boolean isInAnotherPiece(
      final BlockBox room, final List<StructurePiece> pieces, final BlockPos pos) {
    return pieces.stream()
        .map(StructurePiece::getBoundingBox)
        .anyMatch(box -> !box.equals(room) && box.contains(pos));
  }

  private static BlockState surfaceNear(
      final StructureWorldAccess world, final BlockBox room, final int x, final int z) {
    final int awayX = room.getMaxX() + SEARCH_AWAY;
    final int y = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, awayX, z) - 1;
    final BlockState found = world.getBlockState(new BlockPos(awayX, y, z));
    return found.isOpaqueFullCube(world, new BlockPos(awayX, y, z))
        ? found
        : Blocks.DIRT.getDefaultState();
  }

  private static void fill(
      final StructureWorldAccess world,
      final BlockBox room,
      final List<StructurePiece> pieces,
      final int x,
      final int z,
      final int top) {
    final BlockState surface = surfaceNear(world, room, x, z);
    final BlockPos.Mutable pos = new BlockPos.Mutable(x, top, z);
    while (pos.getY() > world.getBottomY() && canFill(world.getBlockState(pos))) {
      if (isOverRoom(room, x, z) || !isInAnotherPiece(room, pieces, pos)) {
        world.setBlockState(pos, pos.getY() == top ? surface : Blocks.DIRT.getDefaultState(), 2);
      }
      pos.move(0, -1, 0);
    }
  }

  private static boolean canFill(final BlockState state) {
    return state.isAir() || state.isReplaceable() || !state.getFluidState().isEmpty();
  }
}
