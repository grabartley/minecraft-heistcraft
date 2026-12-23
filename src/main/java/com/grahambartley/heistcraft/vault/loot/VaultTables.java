package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.VaultType;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class VaultTables {

  private static final String PRIZE_PREFIX = "gameplay/vault_prize/";
  private static final String BONUS_PREFIX = "gameplay/vault_bonus/";
  private static final String GETAWAY_PREFIX = "gameplay/vault_getaway/";

  private VaultTables() {}

  public static RegistryKey<LootTable> prizeFor(final RegistryKey<VaultType> type) {
    return named(PRIZE_PREFIX, type);
  }

  public static RegistryKey<LootTable> bonusFor(final RegistryKey<VaultType> type) {
    return named(BONUS_PREFIX, type);
  }

  public static RegistryKey<LootTable> getawayFor(final RegistryKey<VaultType> type) {
    return named(GETAWAY_PREFIX, type);
  }

  private static RegistryKey<LootTable> named(
      final String prefix, final RegistryKey<VaultType> type) {
    return RegistryKey.of(
        RegistryKeys.LOOT_TABLE,
        Identifier.of(type.getValue().getNamespace(), prefix + type.getValue().getPath()));
  }
}
