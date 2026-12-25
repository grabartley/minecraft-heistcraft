package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import com.grahambartley.heistcraft.passive.LoudPassives;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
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
    return SpeedModifiers.has(entity, DRAGGED)
        && !(entity instanceof PlayerEntity player && LoudPassives.sprintsAtAnyWeight(player));
  }

  public static Burden of(final ServerPlayerEntity player) {
    final RegistryWrapper.WrapperLookup registries = player.getRegistryManager();
    return Burden.of(
        LootBags.carriedBy(player).mapToInt(bag -> LootWeights.inBag(registries, bag)).sum());
  }

  static double speedLost(final PlayerEntity player, final Burden burden) {
    final double usual = -burden.speedLost();
    return switch (burden) {
      case NONE -> burden.speedLost();
      case SLOWED -> -LoudPassives.heavyBagSlow(player, usual);
      case DRAGGED -> -LoudPassives.veryHeavyBagSlow(player, usual);
    };
  }

  public static void weigh(final ServerPlayerEntity player) {
    final Burden burden = of(player);
    show(player, SLOWED, Burden.SLOWED, burden);
    show(player, DRAGGED, Burden.DRAGGED, burden);
    if (player.isSprinting() && stopsSprinting(player)) {
      player.setSprinting(false);
    }
  }

  private static void show(
      final ServerPlayerEntity player,
      final Identifier modifier,
      final Burden shown,
      final Burden carried) {
    if (shown == carried) {
      SpeedModifiers.scale(player, modifier, speedLost(player, shown));
    } else if (SpeedModifiers.has(player, modifier)) {
      SpeedModifiers.clear(player, modifier);
    }
  }
}
