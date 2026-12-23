package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.deed.BindDeedFunction;
import com.grahambartley.heistcraft.vault.deed.DeedRollCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.loot.provider.number.LootNumberProviderType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class VaultLootTypes {

  public static final LootNumberProviderType SCALED_ROLLS =
      new LootNumberProviderType(ScaledRolls.CODEC);
  public static final LootNumberProviderType CREW_SHARE =
      new LootNumberProviderType(CrewShareNumber.CODEC);
  public static final LootNumberProviderType BOX_ROLLS =
      new LootNumberProviderType(BoxRollsNumber.CODEC);

  public static final LootNumberProviderType GETAWAY_ROLLS =
      new LootNumberProviderType(GetawayRollsNumber.CODEC);

  public static final LootNumberProviderType SEALS_PER_SHARE =
      new LootNumberProviderType(SealsPerShare.CODEC);
  public static final LootConditionType SEAL_DUE = new LootConditionType(SealDueCondition.CODEC);
  public static final LootConditionType SKELETON_KEY_ENABLED =
      new LootConditionType(SkeletonKeyEnabledCondition.CODEC);
  public static final LootConditionType DEED_ROLL = new LootConditionType(DeedRollCondition.CODEC);
  public static final LootFunctionType<BindDeedFunction> BIND_DEED =
      new LootFunctionType<>(BindDeedFunction.CODEC);

  private VaultLootTypes() {}

  public static void register() {
    Registry.register(Registries.LOOT_NUMBER_PROVIDER_TYPE, id("vault_rolls"), SCALED_ROLLS);
    Registry.register(Registries.LOOT_NUMBER_PROVIDER_TYPE, id("crew_share"), CREW_SHARE);
    Registry.register(Registries.LOOT_NUMBER_PROVIDER_TYPE, id("box_rolls"), BOX_ROLLS);
    Registry.register(Registries.LOOT_NUMBER_PROVIDER_TYPE, id("getaway_rolls"), GETAWAY_ROLLS);
    Registry.register(Registries.LOOT_NUMBER_PROVIDER_TYPE, id("seals_per_share"), SEALS_PER_SHARE);
    Registry.register(Registries.LOOT_CONDITION_TYPE, id("seal_due"), SEAL_DUE);
    Registry.register(
        Registries.LOOT_CONDITION_TYPE, id("skeleton_key_enabled"), SKELETON_KEY_ENABLED);
    Registry.register(Registries.LOOT_CONDITION_TYPE, id("deed_roll"), DEED_ROLL);
    Registry.register(Registries.LOOT_FUNCTION_TYPE, id("bind_deed"), BIND_DEED);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }
}
