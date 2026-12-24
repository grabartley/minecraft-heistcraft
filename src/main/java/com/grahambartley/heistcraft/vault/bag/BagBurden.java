package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class BagBurden {

  private static final int CHECK_TICKS = 5;
  private static final Identifier SLOWED = Identifier.of(HeistCraft.MOD_ID, "loot_bag_slowed");
  private static final Identifier DRAGGED = Identifier.of(HeistCraft.MOD_ID, "loot_bag_dragged");

  private BagBurden() {}

  static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % CHECK_TICKS == 0) {
            server.getPlayerManager().getPlayerList().forEach(BagBurden::weigh);
          }
        });
  }

  public static boolean stopsSprinting(final LivingEntity entity) {
    return SpeedModifiers.has(entity, DRAGGED);
  }

  public static Burden of(final ServerPlayerEntity player) {
    final RegistryWrapper.WrapperLookup registries = player.getRegistryManager();
    return Burden.of(
        LootBags.carriedBy(player).mapToInt(bag -> LootWeights.inBag(registries, bag)).sum());
  }

  public static void weigh(final ServerPlayerEntity player) {
    final Burden burden = of(player);
    show(player, SLOWED, Burden.SLOWED, burden);
    show(player, DRAGGED, Burden.DRAGGED, burden);
    if (burden == Burden.DRAGGED && player.isSprinting()) {
      player.setSprinting(false);
    }
  }

  private static void show(
      final ServerPlayerEntity player,
      final Identifier modifier,
      final Burden shown,
      final Burden carried) {
    final boolean wanted = shown == carried;
    if (wanted == SpeedModifiers.has(player, modifier)) {
      return;
    }
    if (wanted) {
      SpeedModifiers.scale(player, modifier, shown.speedLost());
    } else {
      SpeedModifiers.clear(player, modifier);
    }
  }
}
