package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Optional;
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

final class NeverDowned {

  private static final RegistryKey<LootCondition> PREDICATE =
      RegistryKey.of(RegistryKeys.PREDICATE, Identifier.of(HeistCraft.MOD_ID, "never_downed"));

  private NeverDowned() {}

  static boolean matches(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    return world
        .getServer()
        .getReloadableRegistries()
        .getRegistryManager()
        .get(RegistryKeys.PREDICATE)
        .getOrEmpty(PREDICATE)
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
