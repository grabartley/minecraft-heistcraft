package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.util.StringIdentifiable;

public enum VaultSwitches implements StringIdentifiable {
  WAYSTATION("waystation", VaultConfig::waystationEnabled, VaultConfig::waystationRarity),
  CUSTOMS_HOUSE("customs_house", VaultConfig::customsHouseEnabled, VaultConfig::customsHouseRarity),
  MINT("mint", VaultConfig::mintEnabled, VaultConfig::mintRarity),
  BANK("bank", VaultConfig::bankEnabled, VaultConfig::bankRarity),
  DEEP_RESERVE("deep_reserve", VaultConfig::deepReserveEnabled, VaultConfig::deepReserveRarity),
  BLACK_TREASURY(
      "black_treasury",
      config ->
          config.blackTreasuryEnabled() && (config.deepReserveEnabled() || config.bankEnabled()),
      VaultConfig::blackTreasuryRarity);

  public static final Codec<VaultSwitches> CODEC =
      StringIdentifiable.createCodec(VaultSwitches::values);

  private final String id;
  private final Predicate<VaultConfig> on;
  private final ToIntFunction<VaultConfig> rarity;

  VaultSwitches(
      final String id, final Predicate<VaultConfig> on, final ToIntFunction<VaultConfig> rarity) {
    this.id = id;
    this.on = on;
    this.rarity = rarity;
  }

  public boolean on(final VaultConfig config) {
    return on.test(config);
  }

  public int rarityPercent(final VaultConfig config) {
    return rarity.applyAsInt(config);
  }

  @Override
  public String asString() {
    return id;
  }
}
