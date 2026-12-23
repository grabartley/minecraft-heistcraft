package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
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

  private static final LootContextType SHARED_LOOT =
      new LootContextType.Builder()
          .require(LootContextParameters.ORIGIN)
          .require(LootContextParameters.THIS_ENTITY)
          .require(CREW_SHARE)
          .build();

  private VaultLootContexts() {}

  static LootContextParameterSet shared(
      final ServerWorld world,
      final Vec3d origin,
      final ServerPlayerEntity player,
      final float luck,
      final int percent) {
    return new LootContextParameterSet.Builder(world)
        .add(LootContextParameters.ORIGIN, origin)
        .add(LootContextParameters.THIS_ENTITY, player)
        .add(CREW_SHARE, percent)
        .luck(luck)
        .build(SHARED_LOOT);
  }

  static int shared(final LootContext context, final int amount) {
    final Integer percent = context.get(CREW_SHARE);
    return percent == null || percent == CrewTake.FULL_PERCENT
        ? amount
        : LootRollScale.shared(amount, percent, context.getRandom().nextFloat());
  }
}
