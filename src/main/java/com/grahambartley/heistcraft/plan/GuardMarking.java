package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.network.GuardMarksPayload;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class GuardMarking {

  public static final double SPYGLASS_REACH = 64.0;

  private static final int TICKS_PER_SECOND = 20;
  private static final int SYNC_EVERY_TICKS = 5;
  private static final SoundCue MARKED =
      SoundCue.block(SoundEvents.ITEM_BOOK_PAGE_TURN, 0.8f, 1.2f).in(SoundCategory.PLAYERS);
  private static final GuardMarkBook BOOK = new GuardMarkBook();
  private static final Map<UUID, MarkDwell> DWELLS = new HashMap<>();
  private static final Map<UUID, Set<Integer>> SENT = new HashMap<>();

  private GuardMarking() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(GuardMarking::watch);
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % SYNC_EVERY_TICKS == 0) {
            sync(server);
          }
        });
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> {
          DWELLS.remove(handler.getPlayer().getUuid());
          SENT.remove(handler.getPlayer().getUuid());
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          BOOK.clear();
          DWELLS.clear();
          SENT.clear();
        });
  }

  public static void mark(
      final ServerWorld world, final ServerPlayerEntity marker, final CountingOrderEntity guard) {
    final long ticks =
        ServerConfigHolder.current().heists().markSeconds() * (long) TICKS_PER_SECOND;
    BOOK.mark(
        guard.getUuid(),
        new GuardMark(
            guard.getId(),
            world.getRegistryKey(),
            marker.getUuid(),
            world.getServer().getTicks() + ticks));
    SENT.clear();
  }

  public static Set<Integer> seenBy(final ServerPlayerEntity player) {
    return BOOK.seenBy(player.getWorld().getRegistryKey(), allies(player.getServer(), player));
  }

  private static void watch(final ServerWorld world) {
    for (final ServerPlayerEntity player : world.getPlayers()) {
      final Optional<ItemStack> blueprint = blueprintBeside(player);
      if (blueprint.isEmpty()) {
        DWELLS.remove(player.getUuid());
        continue;
      }
      final Optional<CountingOrderEntity> sighted = sighted(world, player);
      DWELLS
          .computeIfAbsent(player.getUuid(), id -> new MarkDwell())
          .advance(sighted.map(Entity::getUuid))
          .flatMap(id -> sighted)
          .ifPresent(guard -> marked(world, player, guard, blueprint.get()));
    }
  }

  private static void marked(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final CountingOrderEntity guard,
      final ItemStack blueprint) {
    mark(world, player, guard);
    guard
        .site()
        .filter(site -> !guard.patrolStops().isEmpty())
        .map(site -> DimensionKey.of(world, site))
        .filter(BlueprintItem.recordOf(blueprint)::isBoundTo)
        .ifPresent(
            site ->
                blueprint.set(
                    Blueprints.record(),
                    BlueprintItem.recordOf(blueprint)
                        .withRoute(
                            new GuardRoute(
                                guard.getUuid(),
                                guard.getType().getTranslationKey(),
                                guard.patrolStops()))));
    player.sendMessage(BlueprintText.marked(guard.getName()), true);
    SoundPlayer.shared().toPlayer(player, MARKED);
  }

  private static Optional<ItemStack> blueprintBeside(final ServerPlayerEntity player) {
    if (!player.isUsingSpyglass()) {
      return Optional.empty();
    }
    final Hand other = player.getActiveHand() == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
    final ItemStack held = player.getStackInHand(other);
    return held.isOf(Blueprints.blueprint()) ? Optional.of(held) : Optional.empty();
  }

  private static Optional<CountingOrderEntity> sighted(
      final ServerWorld world, final ServerPlayerEntity player) {
    final Vec3d eye = player.getEyePos();
    final Vec3d look = player.getRotationVec(1.0f);
    final Vec3d far = eye.add(look.multiply(SPYGLASS_REACH));
    final Vec3d end =
        world
            .raycast(
                new RaycastContext(
                    eye,
                    far,
                    RaycastContext.ShapeType.VISUAL,
                    RaycastContext.FluidHandling.NONE,
                    player))
            .getPos();
    final Box sweep = player.getBoundingBox().stretch(end.subtract(eye)).expand(1.0);
    final EntityHitResult hit =
        ProjectileUtil.raycast(
            player,
            eye,
            end,
            sweep,
            entity -> entity instanceof CountingOrderEntity guard && guard.isAlive(),
            eye.squaredDistanceTo(end));
    return hit != null && hit.getEntity() instanceof CountingOrderEntity guard
        ? Optional.of(guard)
        : Optional.empty();
  }

  private static void sync(final MinecraftServer server) {
    BOOK.prune(
        server.getTicks(),
        mark -> {
          final ServerWorld world = server.getWorld(mark.dimension());
          final Entity entity = world == null ? null : world.getEntityById(mark.entityId());
          return entity != null && entity.isAlive();
        });
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      final Set<Integer> seen = seenBy(player);
      if (!seen.equals(SENT.getOrDefault(player.getUuid(), Set.of()))) {
        SENT.put(player.getUuid(), seen);
        ServerPlayNetworking.send(player, new GuardMarksPayload(seen));
      }
    }
  }

  private static Set<UUID> allies(final MinecraftServer server, final ServerPlayerEntity player) {
    return Crews.of(server)
        .roster()
        .crewOf(player.getUuid())
        .map(Crew::members)
        .<Set<UUID>>map(Set::copyOf)
        .orElse(Set.of(player.getUuid()));
  }
}
