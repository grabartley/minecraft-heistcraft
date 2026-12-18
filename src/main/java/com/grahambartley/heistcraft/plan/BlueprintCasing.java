package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.VaultRooms;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;

public final class BlueprintCasing {

  private static final SoundCue CASED =
      SoundCue.block(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.7f, 1.0f)
          .in(SoundCategory.PLAYERS);
  private static final Map<UUID, Watch> CLOCKS = new HashMap<>();

  private BlueprintCasing() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(BlueprintCasing::tick);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> CLOCKS.remove(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          CLOCKS.clear();
          RoomSight.forget();
          VaultRooms.forget();
        });
  }

  public static Optional<Hand> handHolding(final ServerPlayerEntity player) {
    for (final Hand hand : Hand.values()) {
      if (player.getStackInHand(hand).isOf(Blueprints.blueprint())) {
        return Optional.of(hand);
      }
    }
    return Optional.empty();
  }

  private static void tick(final ServerWorld world) {
    for (final ServerPlayerEntity player : world.getPlayers()) {
      final Optional<Hand> hand = handHolding(player);
      if (hand.isEmpty() || player.isSpectator()) {
        CLOCKS.remove(player.getUuid());
      } else {
        survey(world, player, player.getStackInHand(hand.get()));
      }
    }
  }

  private static void survey(
      final ServerWorld world, final ServerPlayerEntity player, final ItemStack stack) {
    final VaultSites sites = VaultSites.of(world);
    BlueprintRecord record = BlueprintItem.recordOf(stack);
    if (!record.isBound()) {
      final Optional<VaultSite> entered = sites.wardAt(player.getBlockPos());
      if (entered.isEmpty()) {
        return;
      }
      final VaultSite site = VaultRooms.of(world, entered.get());
      final BlueprintBinding binding =
          new BlueprintBinding(DimensionKey.of(world, site), site.type(), site.runs());
      record = record.boundTo(binding);
      stack.set(Blueprints.record(), record);
      player.sendMessage(BlueprintText.bound(binding), true);
    }
    final BlueprintBinding binding = record.binding().orElseThrow();
    if (!binding.site().dimension().equals(world.getRegistryKey())) {
      CLOCKS.remove(player.getUuid());
      return;
    }
    final Optional<VaultSite> found = sites.byKey(binding.site().key());
    if (found.isEmpty()) {
      return;
    }
    final VaultSite site = VaultRooms.of(world, found.get());
    final BlueprintRecord checked = record.checkedAgainst(site.runs());
    if (!checked.equals(record)) {
      stack.set(Blueprints.record(), checked);
    }
    if (!checked.records()) {
      CLOCKS.remove(player.getUuid());
      return;
    }
    caseRooms(world, player, stack, site, checked);
  }

  private static void caseRooms(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final ItemStack stack,
      final VaultSite site,
      final BlueprintRecord record) {
    final DimensionKey key = DimensionKey.of(world, site);
    Watch watch = CLOCKS.get(player.getUuid());
    if (watch == null || watch.stack() != stack || !watch.clock().site().equals(key)) {
      watch = new Watch(stack, new CasingClock(key));
      CLOCKS.put(player.getUuid(), watch);
    }
    final CasingClock clock = watch.clock();
    final Set<Integer> inSight = new HashSet<>();
    for (int index = 0; index < site.rooms().size(); index++) {
      if (!record.hasCased(index)
          && RoomSight.sees(world, player, key, index, site.rooms().get(index))) {
        inSight.add(index);
      }
    }
    BlueprintRecord updated = record;
    for (final int index : clock.advance(inSight)) {
      final CasedRoom room = RoomSurvey.of(world, site, index);
      updated = updated.withRoom(room);
      player.sendMessage(BlueprintText.cased(room.name()), true);
      SoundPlayer.shared().toPlayer(player, CASED);
    }
    if (updated != record) {
      stack.set(Blueprints.record(), updated);
    }
  }

  private record Watch(ItemStack stack, CasingClock clock) {}
}
