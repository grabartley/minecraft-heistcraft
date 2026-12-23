package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.Optional;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class VaultLootContexts {

  public static final LootContextParameter<Integer> CREW_SHARE =
      new LootContextParameter<>(Identifier.of(HeistCraft.MOD_ID, "crew_share"));

  public static final LootContextParameter<VaultType.BoxRolls> BOX_ROLLS =
      new LootContextParameter<>(Identifier.of(HeistCraft.MOD_ID, "box_rolls"));

  public static final LootContextParameter<Integer> EXTRA_GETAWAY_ROLLS =
      new LootContextParameter<>(Identifier.of(HeistCraft.MOD_ID, "extra_getaway_rolls"));

  private static final LootContextType SHARED_LOOT =
      new LootContextType.Builder()
          .require(LootContextParameters.ORIGIN)
          .require(LootContextParameters.THIS_ENTITY)
          .require(CREW_SHARE)
          .allow(BOX_ROLLS)
          .allow(EXTRA_GETAWAY_ROLLS)
          .build();

  private VaultLootContexts() {}

  private static LootContextParameterSet.Builder shared(
      final ServerWorld world,
      final Vec3d origin,
      final ServerPlayerEntity player,
      final int percent) {
    return new LootContextParameterSet.Builder(world)
        .add(LootContextParameters.ORIGIN, origin)
        .add(LootContextParameters.THIS_ENTITY, player)
        .add(CREW_SHARE, percent)
        .luck(player.getLuck());
  }

  static LootContextParameterSet box(
      final ServerWorld world,
      final Vec3d origin,
      final ServerPlayerEntity player,
      final int percent,
      final Optional<VaultType.BoxRolls> rolls) {
    return shared(world, origin, player, percent)
        .addOptional(BOX_ROLLS, rolls.orElse(null))
        .build(SHARED_LOOT);
  }

  static LootContextParameterSet getaway(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final int percent,
      final int extraRolls) {
    return shared(world, player.getPos(), player, percent)
        .add(EXTRA_GETAWAY_ROLLS, extraRolls)
        .build(SHARED_LOOT);
  }

  static int shared(final LootContext context, final int amount) {
    final Integer percent = context.get(CREW_SHARE);
    return percent == null || percent == CrewTake.FULL_PERCENT
        ? amount
        : LootRollScale.shared(amount, percent, context.getRandom().nextFloat());
  }
}
