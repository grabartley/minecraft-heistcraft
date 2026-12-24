package com.grahambartley.heistcraft.village.theft;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ChestHandling {

  private ChestHandling() {}

  public static <T> T handle(
      final ServerPlayerEntity player, final BlockPos pos, final Supplier<T> action) {
    final List<OwnedChest> owned = ownedAt(player.getWorld(), List.of(pos));
    final T result = action.get();
    blameForMissing(player, owned);
    return result;
  }

  public static void blast(
      final World world,
      final DamageSource blast,
      final List<BlockPos> reached,
      final Runnable explosion) {
    if (!(blast.getAttacker() instanceof ServerPlayerEntity player)) {
      explosion.run();
      return;
    }
    final List<OwnedChest> owned = ownedAt(world, reached);
    explosion.run();
    blameForMissing(player, owned);
  }

  private static List<OwnedChest> ownedAt(final World world, final List<BlockPos> places) {
    return places.stream()
        .filter(pos -> world.getBlockState(pos).hasBlockEntity())
        .map(world::getBlockEntity)
        .map(OwnedChest::of)
        .flatMap(Optional::stream)
        .toList();
  }

  private static void blameForMissing(
      final ServerPlayerEntity player, final List<OwnedChest> owned) {
    owned.stream().filter(OwnedChest::isGone).forEach(chest -> chest.stolenBy(player));
  }
}
