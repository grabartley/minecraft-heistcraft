package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.attachment.AttachmentHolders;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.Heightmap;

public final class Doorstep {

  private static final double LOW_ENOUGH_TO_WALK_OVER = 0.25;
  private static final int BESIDE = 2;
  private static final int OPEN_CAVERN = 16;

  private Doorstep() {}

  public static BlockPos of(final ServerWorld world, final VaultSite site) {
    return walkedTo(world, site).or(() -> aboveTheStep(world, site)).orElseGet(site::entrance);
  }

  public static Optional<BlockPos> walkedTo(final ServerWorld world, final VaultSite site) {
    final List<BlockPos> otherWays =
        Stream.of(VaultWay.values())
            .filter(way -> way != VaultWay.MAIN)
            .flatMap(way -> way.marks(site).stream())
            .toList();
    return new WayOutWalk(new Blocks(world, otherWays))
        .nearest(
            stepOutside(world, site).orElseGet(site::entrance),
            feet -> !site.contains(feet) || !site.warded(feet) && inTheOpen(world, feet));
  }

  private static Optional<BlockPos> aboveTheStep(final ServerWorld world, final VaultSite site) {
    return stepOutside(world, site)
        .filter(step -> world.getDimension().hasSkyLight())
        .map(step -> world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, step))
        .filter(top -> top.getY() > world.getBottomY());
  }

  private static Optional<BlockPos> stepOutside(final ServerWorld world, final VaultSite site) {
    return threshold(world, site).map(door -> door.floor().up().offset(door.out()));
  }

  public static Optional<VaultThreshold> threshold(final ServerWorld world, final VaultSite site) {
    final ChunkPos home = new ChunkPos(site.key());
    return VaultStarts.in(world.getChunk(home.x, home.z), site)
        .filter(start -> start.getStructure() instanceof VaultStructure)
        .flatMap(start -> ((VaultStructure) start.getStructure()).mainDoor(start.getChildren()));
  }

  private static boolean inTheOpen(final ServerWorld world, final BlockPos feet) {
    if (world.getDimension().hasSkyLight()) {
      return world.getTopY(Heightmap.Type.MOTION_BLOCKING, feet.getX(), feet.getZ()) <= feet.getY();
    }
    return IntStream.rangeClosed(1, OPEN_CAVERN)
        .allMatch(rise -> world.getBlockState(feet.up(rise)).isAir());
  }

  private record Blocks(ServerWorld world, List<BlockPos> otherWays) implements WayOutWalk.Terrain {

    @Override
    public boolean clear(final BlockPos pos) {
      final BlockState state = world.getBlockState(pos);
      return state.getFluidState().isEmpty()
          && otherWays.stream().noneMatch(way -> way.isWithinDistance(pos, BESIDE))
          && (opens(state)
              || state.isIn(BlockTags.CLIMBABLE)
              || height(state, pos) <= LOW_ENOUGH_TO_WALK_OVER);
    }

    @Override
    public boolean holdsUp(final BlockPos pos) {
      final double height = height(world.getBlockState(pos), pos);
      return height > LOW_ENOUGH_TO_WALK_OVER && height <= 1.0;
    }

    @Override
    public boolean climbable(final BlockPos pos) {
      return world.getBlockState(pos).isIn(BlockTags.CLIMBABLE);
    }

    private static boolean opens(final BlockState state) {
      return AttachmentHolders.holds(state.getBlock())
          || state.getBlock() instanceof FenceGateBlock;
    }

    private double height(final BlockState state, final BlockPos pos) {
      final VoxelShape shape = state.getCollisionShape(world, pos);
      return shape.isEmpty() ? 0.0 : shape.getMax(Direction.Axis.Y);
    }
  }
}
