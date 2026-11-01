package com.grahambartley.moredoors.vault.world;

import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.StructureWorldAccess;

public record VaultApproach(BlockPos floor, Direction out) {

  public static final int LENGTH = 24;
  private static final int HEADROOM = 3;
  private static final int LOWEST_FILL = 64;

  public enum Step {
    NONE,
    CUT_UP,
    BUILD_DOWN
  }

  public static Step stepAt(
      final int away, final int floorY, final boolean rockOverUpLine, final int ground) {
    if (rockOverUpLine) {
      return Step.CUT_UP;
    }
    return ground < floorY - away ? Step.BUILD_DOWN : Step.NONE;
  }

  void lay(final StructureWorldAccess world, final BlockBox chunk, final List<StructurePiece> all) {
    final ChunkPos here = new ChunkPos(chunk.getMinX() >> 4, chunk.getMinZ() >> 4);
    final Direction side = out.rotateYClockwise();
    for (int away = 1; away <= LENGTH; away++) {
      for (int across = -1; across <= 1; across++) {
        final BlockPos at = floor.offset(out, away).offset(side, across);
        if (Math.abs((at.getX() >> 4) - here.x) <= 1
            && Math.abs((at.getZ() >> 4) - here.z) <= 1
            && !isBuilt(all, at)) {
          column(world, at, away);
        }
      }
    }
  }

  private static boolean isBuilt(final List<StructurePiece> pieces, final BlockPos at) {
    return pieces.stream()
        .anyMatch(
            piece ->
                piece
                    .getBoundingBox()
                    .contains(
                        at.withY(
                            Math.clamp(
                                at.getY(),
                                piece.getBoundingBox().getMinY(),
                                piece.getBoundingBox().getMaxY()))));
  }

  private void column(final StructureWorldAccess world, final BlockPos at, final int away) {
    final BlockPos upFeet = at.up(away + 1);
    final Step step = stepAt(away, floor.getY(), isRock(world, upFeet), groundUnder(world, at));
    switch (step) {
      case CUT_UP -> cutUp(world, upFeet);
      case BUILD_DOWN -> buildDown(world, at.down(away));
      default -> {}
    }
  }

  private static boolean isRock(final StructureWorldAccess world, final BlockPos pos) {
    return world.getBlockState(pos).isOpaqueFullCube(world, pos);
  }

  private static int groundUnder(final StructureWorldAccess world, final BlockPos at) {
    final BlockPos.Mutable pos = at.mutableCopy();
    final int lowest = Math.max(world.getBottomY(), at.getY() - LOWEST_FILL);
    while (pos.getY() > lowest && canFill(world.getBlockState(pos))) {
      pos.move(Direction.DOWN);
    }
    return pos.getY();
  }

  private static boolean canFill(final BlockState state) {
    return state.isAir() || state.isReplaceable() || !state.getFluidState().isEmpty();
  }

  private void cutUp(final StructureWorldAccess world, final BlockPos feet) {
    world.setBlockState(feet.down(), stair(out), 2);
    for (int up = 0; up < HEADROOM; up++) {
      if (world.getBlockState(feet.up(up)).getHardness(world, feet.up(up)) >= 0) {
        world.setBlockState(feet.up(up), Blocks.AIR.getDefaultState(), 2);
      }
    }
  }

  private void buildDown(final StructureWorldAccess world, final BlockPos tread) {
    world.setBlockState(tread, stair(out.getOpposite()), 2);
    final BlockPos.Mutable pos = tread.mutableCopy().move(Direction.DOWN);
    final int lowest = Math.max(world.getBottomY(), tread.getY() - LOWEST_FILL);
    while (pos.getY() > lowest && canFill(world.getBlockState(pos))) {
      world.setBlockState(pos, Blocks.COBBLED_DEEPSLATE.getDefaultState(), 2);
      pos.move(Direction.DOWN);
    }
  }

  private static BlockState stair(final Direction facing) {
    return Blocks.COBBLED_DEEPSLATE_STAIRS.getDefaultState().with(StairsBlock.FACING, facing);
  }
}
