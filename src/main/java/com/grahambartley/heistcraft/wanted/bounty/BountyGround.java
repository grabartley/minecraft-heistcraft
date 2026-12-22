package com.grahambartley.heistcraft.wanted.bounty;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class BountyGround {

  static final double NEAREST = 64.0;
  static final double FURTHEST = 96.0;
  static final double KEEPS_FROM_HOME = 48.0;

  private static final int TRIES = 8;
  private static final int STEP = 2;
  private static final int MOST_CLIMB = 3;
  private static final List<BlockPos> AROUND =
      List.of(
          BlockPos.ORIGIN,
          new BlockPos(STEP, 0, 0),
          new BlockPos(-STEP, 0, 0),
          new BlockPos(0, 0, STEP),
          new BlockPos(0, 0, -STEP),
          new BlockPos(STEP, 0, STEP),
          new BlockPos(-STEP, 0, STEP),
          new BlockPos(STEP, 0, -STEP),
          new BlockPos(-STEP, 0, -STEP));

  private BountyGround() {}

  static boolean allows(final RegistryKey<World> world, final Difficulty difficulty) {
    return world != World.NETHER && world != World.END && difficulty != Difficulty.PEACEFUL;
  }

  public static List<BlockPos> find(
      final ServerPlayerEntity player, final List<? extends EntityType<?>> party) {
    final ServerWorld world = player.getServerWorld();
    final Optional<BlockPos> home = homeIn(world, player);
    for (int attempt = 0; attempt < TRIES; attempt++) {
      final BlockPos middle = inRing(player.getBlockPos(), world.getRandom());
      final List<BlockPos> spots = spotsAround(world, player, home, middle, party);
      if (spots.size() == party.size()) {
        return spots;
      }
    }
    return List.of();
  }

  static BlockPos inRing(final BlockPos player, final Random random) {
    final double angle = random.nextDouble() * 2.0 * Math.PI;
    final double reach = NEAREST + random.nextDouble() * (FURTHEST - NEAREST);
    return player.add(
        (int) Math.round(Math.cos(angle) * reach), 0, (int) Math.round(Math.sin(angle) * reach));
  }

  static boolean isInRing(final BlockPos player, final BlockPos spot) {
    final double away = across(player, spot);
    return away >= NEAREST && away <= FURTHEST;
  }

  static boolean keepsFromHome(final BlockPos home, final BlockPos spot) {
    return across(home, spot) >= KEEPS_FROM_HOME;
  }

  private static double across(final BlockPos one, final BlockPos other) {
    return Math.hypot(one.getX() - other.getX(), one.getZ() - other.getZ());
  }

  private static Optional<BlockPos> homeIn(
      final ServerWorld world, final ServerPlayerEntity player) {
    final BlockPos chosen = player.getSpawnPointPosition();
    final GlobalPos respawn =
        chosen == null
            ? GlobalPos.create(World.OVERWORLD, world.getSpawnPos())
            : GlobalPos.create(player.getSpawnPointDimension(), chosen);
    return homeIn(world.getRegistryKey(), respawn);
  }

  static Optional<BlockPos> homeIn(final RegistryKey<World> world, final GlobalPos respawn) {
    return respawn.dimension() == world ? Optional.of(respawn.pos()) : Optional.empty();
  }

  private static List<BlockPos> spotsAround(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final Optional<BlockPos> home,
      final BlockPos middle,
      final List<? extends EntityType<?>> party) {
    final List<BlockPos> spots = new ArrayList<>();
    if (!world.shouldTickEntity(middle)) {
      return spots;
    }
    final int height = surface(world, middle).getY();
    for (final BlockPos offset : AROUND) {
      if (spots.size() == party.size()) {
        break;
      }
      final BlockPos beside = middle.add(offset);
      if (!world.shouldTickEntity(beside)
          || !isInRing(player.getBlockPos(), beside)
          || home.filter(at -> !keepsFromHome(at, beside)).isPresent()) {
        continue;
      }
      final BlockPos spot = surface(world, beside);
      if (Math.abs(spot.getY() - height) <= MOST_CLIMB
          && stands(world, spot, party.get(spots.size()))) {
        spots.add(spot);
      }
    }
    return spots;
  }

  private static BlockPos surface(final ServerWorld world, final BlockPos column) {
    return world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
  }

  private static boolean stands(
      final ServerWorld world, final BlockPos spot, final EntityType<?> type) {
    final BlockPos floor = spot.down();
    return world.getFluidState(floor).isEmpty()
        && world.getFluidState(spot).isEmpty()
        && world.getBlockState(floor).isSideSolidFullSquare(world, floor, Direction.UP)
        && world.isSkyVisible(spot)
        && world.isSpaceEmpty(type.getSpawnBox(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5));
  }
}
