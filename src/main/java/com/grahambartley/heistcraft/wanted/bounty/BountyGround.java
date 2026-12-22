package com.grahambartley.heistcraft.wanted.bounty;

import com.grahambartley.shared.chunks.SurfaceRing;
import com.grahambartley.shared.chunks.SurfaceSpots;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public final class BountyGround {

  static final SurfaceRing RING = new SurfaceRing(64.0, 96.0);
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
    for (int attempt = 0; attempt < TRIES; attempt++) {
      final BlockPos middle =
          RING.column(player.getBlockPos(), player.getServerWorld().getRandom());
      final List<BlockPos> spots = around(player, middle, party);
      if (spots.size() == party.size()) {
        return spots;
      }
    }
    return List.of();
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

  public static List<BlockPos> around(
      final ServerPlayerEntity player,
      final BlockPos middle,
      final List<? extends EntityType<?>> party) {
    final ServerWorld world = player.getServerWorld();
    final Optional<BlockPos> home = homeIn(world, player);
    final List<BlockPos> spots = new ArrayList<>();
    for (final BlockPos offset : AROUND) {
      if (spots.size() == party.size()) {
        break;
      }
      final BlockPos beside = middle.add(offset);
      if (!world.shouldTickEntity(beside)
          || !RING.holds(player.getBlockPos(), beside)
          || home.filter(at -> !keepsFromHome(at, beside)).isPresent()) {
        continue;
      }
      SurfaceSpots.standing(world, beside)
          .filter(spot -> spots.isEmpty() || isLevelWith(spots.getFirst(), spot))
          .filter(spot -> fits(world, spot, party.get(spots.size())))
          .ifPresent(spots::add);
    }
    return spots;
  }

  private static boolean isLevelWith(final BlockPos first, final BlockPos spot) {
    return Math.abs(spot.getY() - first.getY()) <= MOST_CLIMB;
  }

  private static boolean fits(
      final ServerWorld world, final BlockPos spot, final EntityType<?> type) {
    return !type.isInvalidSpawn(world.getBlockState(spot))
        && world.isSpaceEmpty(type.getSpawnBox(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5));
  }
}
