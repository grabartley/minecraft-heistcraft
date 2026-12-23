package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

enum PlayerPredicate {
  NEVER_DOWNED("never_downed"),
  HELPLESS("helpless");

  private final RegistryKey<LootCondition> key;

  PlayerPredicate(final String name) {
    this.key = RegistryKey.of(RegistryKeys.PREDICATE, Identifier.of(HeistCraft.MOD_ID, name));
  }

  Predicate<ServerPlayerEntity> askedOncePerPlayer() {
    final Map<UUID, Boolean> answers = new HashMap<>();
    return player -> answers.computeIfAbsent(player.getUuid(), id -> matches(player));
  }

  boolean matches(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    return world
        .getServer()
        .getReloadableRegistries()
        .getRegistryManager()
        .get(RegistryKeys.PREDICATE)
        .getOrEmpty(key)
        .filter(predicate -> predicate.test(contextOf(player, world)))
        .isPresent();
  }

  private static LootContext contextOf(final ServerPlayerEntity player, final ServerWorld world) {
    return new LootContext.Builder(
            new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, player.getPos())
                .add(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.COMMAND))
        .build(Optional.empty());
  }
}
