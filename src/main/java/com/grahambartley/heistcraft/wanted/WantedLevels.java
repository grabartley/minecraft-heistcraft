package com.grahambartley.heistcraft.wanted;

import com.grahambartley.heistcraft.awareness.CrimeSeen;
import com.grahambartley.heistcraft.awareness.HeistMasks;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.KnownFaces;
import com.grahambartley.heistcraft.awareness.Onlookers;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.wanted.bounty.BountyParties;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.GlobalPos;

public final class WantedLevels {

  private static final int TICKS_PER_SECOND = 20;
  private static final double TRADES_WITHIN = 16.0;
  private static final SoundCue RAISED = SoundCue.block(DoorSoundEvents.VAULT_KLAXON, 0.25f, 1.0f);

  private WantedLevels() {}

  public static void register() {
    CrimeSeen.EVENT.register(
        (world, witness, player, act) -> {
          if (!act.masked() && act.crime().mindedBy() == Onlookers.ORDER) {
            identify(
                player,
                record -> record.seen(act.crime().isGrave(), WantedLook.of(player), at(player)));
          }
        });
    VaultEvents.FAILSAFE_RAN.register(WantedLevels::failsafeRan);
    ServerEntityEvents.EQUIPMENT_CHANGE.register(
        (entity, slot, before, after) -> {
          if (entity instanceof ServerPlayerEntity player && player.isAlive()) {
            changedClothes(player, slot);
          }
        });
    ServerPlayerEvents.AFTER_RESPAWN.register(
        (before, player, alive) -> {
          if (!alive) {
            change(player, record -> record.knownAs(WantedLook.of(player)));
          }
        });
    KnownFaces.install(
        new KnownFaces.Lookup() {
          @Override
          public boolean isKnown(final MinecraftServer server, final UUID player) {
            return recordOf(server, player).isKnown();
          }

          @Override
          public boolean isNotorious(final MinecraftServer server, final UUID player) {
            return recordOf(server, player).isNotorious();
          }
        });
    WantedClock.register();
    WantedSync.register();
    BountyParties.register();
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % TICKS_PER_SECOND != 0) {
            return;
          }
          WantedClock.second(server, isOn());
          BountyParties.second(server);
          WantedSync.refresh(server);
        });
  }

  public static int of(final ServerPlayerEntity player) {
    return recordOf(player.getServer(), player.getUuid()).level();
  }

  private static WantedRecord recordOf(final MinecraftServer server, final UUID player) {
    return isOn() ? WantedRecords.of(server).of(player) : WantedRecord.CLEAN;
  }

  public static void lower(final ServerPlayerEntity player) {
    apply(player, WantedRecord::lowered);
  }

  private static boolean isOn() {
    return ServerConfigHolder.current().wanted().wantedEnabled();
  }

  private static void failsafeRan(final ServerWorld world, final VaultSite site) {
    for (final ServerPlayerEntity player : world.getPlayers()) {
      if (player.isAlive() && !VaultWards.isExempt(player) && site.warded(player.getBlockPos())) {
        identify(player, record -> record.ranTheFailsafe(WantedLook.of(player), at(player)));
      }
    }
  }

  private static void identify(
      final ServerPlayerEntity player, final UnaryOperator<WantedRecord> change) {
    if (HeistMasks.hides(player)) {
      return;
    }
    final int before = of(player);
    change(player, change);
    if (of(player) > before) {
      SoundPlayer.shared().toPlayer(player, RAISED);
    }
  }

  private static void changedClothes(final ServerPlayerEntity player, final EquipmentSlot slot) {
    if (!WantedLook.SLOTS.contains(slot) || of(player) == WantedRecord.NONE) {
      return;
    }
    final WantedLook worn = WantedLook.of(player);
    if (HeistWatchers.isSeen(player.getServerWorld(), player)) {
      change(
          player,
          record ->
              record.knownAs(record.look().map(look -> look.withSlot(slot, worn)).orElse(worn)));
    } else {
      change(player, record -> record.changedInto(worn));
    }
  }

  static void change(final ServerPlayerEntity player, final UnaryOperator<WantedRecord> change) {
    final int before = of(player);
    apply(player, change);
    if (of(player) != before) {
      endTradeWithAFence(player);
    }
  }

  private static void endTradeWithAFence(final ServerPlayerEntity player) {
    final boolean trading =
        !player
            .getServerWorld()
            .getEntitiesByClass(
                VillagerEntity.class,
                player.getBoundingBox().expand(TRADES_WITHIN),
                villager -> villager.getCustomer() == player && Fences.isFence(villager))
            .isEmpty();
    if (trading) {
      player.closeHandledScreen();
    }
  }

  private static void apply(
      final ServerPlayerEntity player, final UnaryOperator<WantedRecord> change) {
    if (!isOn()) {
      return;
    }
    WantedRecords.of(player.getServer()).change(player.getUuid(), change);
    WantedSync.refresh(player);
  }

  private static GlobalPos at(final ServerPlayerEntity player) {
    return GlobalPos.create(player.getWorld().getRegistryKey(), player.getBlockPos());
  }
}
