package com.grahambartley.heistcraft.wanted.bounty;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.WantedConfig;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import com.grahambartley.shared.awareness.api.Watcher;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;

public final class BountyParties {

  private static final int SECONDS_PER_MINUTE = 60;
  private static final double FOLLOWS_FROM = 48.0;
  private static final List<EntityType<? extends CountingOrderEntity>> PARTY =
      List.of(
          VaultEnemies.BAILIFF, VaultEnemies.TURNKEY, VaultEnemies.TURNKEY, VaultEnemies.TURNKEY);
  private static final List<CountingOrderEntity> STRAGGLERS = new ArrayList<>();

  private BountyParties() {}

  public static void register() {
    ServerEntityEvents.ENTITY_LOAD.register(
        (entity, world) -> {
          if (entity instanceof CountingOrderEntity member
              && member.bountyParty().filter(id -> !isHunting(world, id)).isPresent()) {
            STRAGGLERS.add(member);
          }
        });
    ServerEntityEvents.ENTITY_UNLOAD.register(
        (entity, world) -> {
          final Entity.RemovalReason reason = entity.getRemovalReason();
          if (entity instanceof CountingOrderEntity member
              && reason != null
              && reason.shouldDestroy()) {
            member.bountyParty().ifPresent(id -> leave(world.getServer(), id, member.getUuid()));
          }
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (entity instanceof CountingOrderEntity member) {
            member
                .bountyParty()
                .ifPresent(
                    id -> {
                      leave(member.getServer(), id, member.getUuid());
                      member.leaveBountyParty();
                    });
          }
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> STRAGGLERS.clear());
  }

  public static void second(final MinecraftServer server) {
    STRAGGLERS.stream()
        .filter(member -> member.bountyParty().filter(id -> !hunts(server, id)).isPresent())
        .forEach(BountyParties::vanish);
    STRAGGLERS.clear();
    final WantedConfig config = ServerConfigHolder.current().wanted();
    final WantedRecords records = WantedRecords.of(server);
    for (final BountyParty party : records.parties()) {
      hunt(server, records, party, config.sendsBountyParties());
    }
    if (config.sendsBountyParties()) {
      server
          .getPlayerManager()
          .getPlayerList()
          .forEach(player -> countDown(records, player, config.bountyIntervalMinutes()));
    }
  }

  private static void countDown(
      final WantedRecords records, final ServerPlayerEntity player, final int minutes) {
    final WantedRecord record = records.of(player.getUuid());
    if (record.level() < WantedRecord.HUNTED) {
      return;
    }
    final int due = minutes * SECONDS_PER_MINUTE;
    final int waited = Math.min(due, record.huntedSeconds() + 1);
    final boolean sent = waited >= due && send(player);
    records.change(player.getUuid(), current -> current.withHuntedSeconds(sent ? 0 : waited));
  }

  public static boolean send(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    if (!WatcherSight.seeable(player)
        || !BountyGround.allows(world.getRegistryKey(), world.getDifficulty())) {
      return false;
    }
    final List<BlockPos> spots = BountyGround.find(player, PARTY);
    return !spots.isEmpty() && sendTo(player, spots);
  }

  public static boolean sendTo(final ServerPlayerEntity player, final List<BlockPos> spots) {
    final ServerWorld world = player.getServerWorld();
    final UUID party = UUID.randomUUID();
    final List<CountingOrderEntity> members = new ArrayList<>();
    for (int at = 0; at < PARTY.size(); at++) {
      final CountingOrderEntity member = PARTY.get(at).create(world);
      if (member == null) {
        continue;
      }
      final BlockPos spot = spots.get(at);
      member.refreshPositionAndAngles(spot, world.random.nextFloat() * 360.0f, 0.0f);
      member.initialize(world, world.getLocalDifficulty(spot), SpawnReason.EVENT, null);
      Objects.requireNonNull(member.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE))
          .setBaseValue(FOLLOWS_FROM);
      member.joinBountyParty(party, player.getUuid());
      if (world.spawnEntity(member)) {
        members.add(member);
      }
    }
    if (members.isEmpty()) {
      return false;
    }
    WantedRecords.of(world.getServer())
        .keep(
            new BountyParty(
                party,
                player.getUuid(),
                members.stream().map(Entity::getUuid).toList(),
                GlobalPos.create(world.getRegistryKey(), spots.getFirst()),
                0));
    members.forEach(member -> holdOn(member, player));
    return true;
  }

  private static void hunt(
      final MinecraftServer server,
      final WantedRecords records,
      final BountyParty party,
      final boolean allowed) {
    final ServerPlayerEntity target = server.getPlayerManager().getPlayer(party.target());
    final List<CountingOrderEntity> members = loaded(server, party);
    final BountyParty placed =
        nearest(members, target)
            .map(
                member ->
                    party.seenAt(
                        GlobalPos.create(member.getWorld().getRegistryKey(), member.getBlockPos())))
            .orElse(party);
    final BountyParty after = placed.second(target != null && isNear(placed, target));
    if (!allowed
        || after.hasGivenUp()
        || records.of(party.target()).level() < WantedRecord.HUNTED) {
      records.disband(party.id());
      members.forEach(BountyParties::vanish);
      return;
    }
    records.keep(after);
    if (target != null) {
      members.forEach(member -> holdOn(member, target));
    }
  }

  private static void holdOn(final CountingOrderEntity member, final ServerPlayerEntity target) {
    if (member.getWorld() != target.getWorld()
        || Stuns.seesNothing(member)
        || !WatcherSight.seeable(target)) {
      return;
    }
    final Watcher watcher = Watcher.of(member);
    HeistWatchers.CHANNEL.alert(watcher, target);
    HeistWatchers.CHANNEL.holdUntilReleased(watcher, target);
    HeistWatchers.CHANNEL.saw(watcher, target, target.getPos());
  }

  private static boolean isNear(final BountyParty party, final ServerPlayerEntity target) {
    return party.lastSeen().dimension() == target.getWorld().getRegistryKey()
        && party.lastSeen().pos().isWithinDistance(target.getPos(), BountyParty.GIVES_UP_BEYOND);
  }

  private static Optional<CountingOrderEntity> nearest(
      final List<CountingOrderEntity> members, final ServerPlayerEntity target) {
    return members.stream()
        .min(
            Comparator.comparingDouble(
                member ->
                    target == null || member.getWorld() != target.getWorld()
                        ? Double.MAX_VALUE
                        : member.squaredDistanceTo(target)));
  }

  private static List<CountingOrderEntity> loaded(
      final MinecraftServer server, final BountyParty party) {
    return party.members().stream()
        .flatMap(
            id ->
                StreamSupport.stream(server.getWorlds().spliterator(), false)
                    .map(world -> world.getEntity(id)))
        .filter(CountingOrderEntity.class::isInstance)
        .map(CountingOrderEntity.class::cast)
        .toList();
  }

  private static void vanish(final CountingOrderEntity member) {
    member.getWorld().sendEntityStatus(member, EntityStatuses.ADD_DEATH_PARTICLES);
    member.discard();
  }

  private static void leave(final MinecraftServer server, final UUID party, final UUID member) {
    final WantedRecords records = WantedRecords.of(server);
    records.parties().stream()
        .filter(found -> found.id().equals(party))
        .forEach(found -> records.keep(found.without(member)));
  }

  private static boolean isHunting(final ServerWorld world, final UUID party) {
    return hunts(world.getServer(), party);
  }

  private static boolean hunts(final MinecraftServer server, final UUID party) {
    return WantedRecords.of(server).isHunting(party);
  }
}
