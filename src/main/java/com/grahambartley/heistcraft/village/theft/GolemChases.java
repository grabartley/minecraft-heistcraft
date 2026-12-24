package com.grahambartley.heistcraft.village.theft;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class GolemChases {

  private static final int REMIND_TICKS = 10;
  private static final List<GolemChase> CHASES = new ArrayList<>();

  private GolemChases() {}

  static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % REMIND_TICKS == 0) {
            tick(server);
          }
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> CHASES.clear());
  }

  static void start(
      final ServerWorld world,
      final Village village,
      final ServerPlayerEntity player,
      final BlockPos chest) {
    final long now = world.getServer().getTicks();
    final Optional<GolemChase> running =
        CHASES.stream()
            .filter(chase -> chase.isFor(world.getRegistryKey(), village, player.getUuid()))
            .findFirst();
    running.ifPresentOrElse(
        chase -> chase.restart(now),
        () -> CHASES.add(new GolemChase(world.getRegistryKey(), village, player.getUuid(), now)));
    VillageBell.raiseTheAlarm(world, village, chest);
  }

  private static void tick(final MinecraftServer server) {
    final Iterator<GolemChase> chases = CHASES.iterator();
    while (chases.hasNext()) {
      final GolemChase chase = chases.next();
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(chase.player());
      final ServerWorld world = server.getWorld(chase.world());
      final boolean over = chase.isOver(server.getTicks());
      if (world == null || player == null) {
        if (over) {
          chases.remove();
        }
      } else if (over || gotAway(world, chase, player)) {
        golemsIn(world, chase).forEach(golem -> VillageGolems.standDown(golem, player));
        chases.remove();
      } else {
        hunt(world, chase, player);
      }
    }
  }

  private static boolean gotAway(
      final ServerWorld world, final GolemChase chase, final ServerPlayerEntity player) {
    return !player.isAlive()
        || player.getServerWorld() != world
        || chase.isEscapedBy(player.getPos());
  }

  private static void hunt(
      final ServerWorld world, final GolemChase chase, final ServerPlayerEntity player) {
    VillageGolems.of(world, chase.village()).forEach(golem -> chase.golems().add(golem.getUuid()));
    golemsIn(world, chase)
        .filter(golem -> golem.canTarget(player))
        .forEach(
            golem -> {
              golem.setTarget(player);
              if (golem.getTarget() == player && chase.tellOnce()) {
                VillageNotices.tell(player, VillageNotice.GOLEMS);
              }
            });
  }

  private static Stream<IronGolemEntity> golemsIn(final ServerWorld world, final GolemChase chase) {
    return chase.golems().stream()
        .map(world::getEntity)
        .filter(IronGolemEntity.class::isInstance)
        .map(IronGolemEntity.class::cast)
        .filter(IronGolemEntity::isAlive);
  }
}
