package com.grahambartley.heistcraft.config;

import static com.grahambartley.heistcraft.config.ConfigJson.readBoolean;
import static com.grahambartley.heistcraft.config.ConfigJson.readInt;

import com.google.gson.JsonObject;

final class VaultConfigJson {

  private VaultConfigJson() {}

  static JsonObject write(final VaultConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty("vaultsEnabled", config.vaultsEnabled());
    section.addProperty("waystationEnabled", config.waystationEnabled());
    section.addProperty("customsHouseEnabled", config.customsHouseEnabled());
    section.addProperty("mintEnabled", config.mintEnabled());
    section.addProperty("bankEnabled", config.bankEnabled());
    section.addProperty("deepReserveEnabled", config.deepReserveEnabled());
    section.addProperty("blackTreasuryEnabled", config.blackTreasuryEnabled());
    section.addProperty("vaultRarity", config.vaultRarity());
    section.addProperty("waystationRarity", config.waystationRarity());
    section.addProperty("customsHouseRarity", config.customsHouseRarity());
    section.addProperty("mintRarity", config.mintRarity());
    section.addProperty("bankRarity", config.bankRarity());
    section.addProperty("deepReserveRarity", config.deepReserveRarity());
    section.addProperty("blackTreasuryRarity", config.blackTreasuryRarity());
    section.addProperty("heatStirring", config.heatStirring());
    section.addProperty("heatAlarm", config.heatAlarm());
    section.addProperty("heatFailsafe", config.heatFailsafe());
    section.addProperty("heatResetMinutes", config.heatResetMinutes());
    section.addProperty("disconnectHoldMinutes", config.disconnectHoldMinutes());
    section.addProperty("sealsPerReserve", config.sealsPerReserve());
    section.addProperty("heatGain", config.heatGain());
    section.addProperty("heatCooling", config.heatCooling());
    section.addProperty("enemyScale", config.enemyScale());
    section.addProperty("failsafesEnabled", config.failsafesEnabled());
    section.addProperty("failsafeWarningSeconds", config.failsafeWarningSeconds());
    section.addProperty("failsafeLavaDestroysItems", config.failsafeLavaDestroysItems());
    section.addProperty("rearmDays", config.rearmDays());
    section.addProperty("perPlayerLoot", config.perPlayerLoot());
    section.addProperty("vaultLootScale", config.vaultLootScale());
    section.addProperty("drillEnabled", config.drillEnabled());
    section.addProperty("drillSeconds", config.drillSeconds());
    section.addProperty("sealsRequired", config.sealsRequired());
    section.addProperty("deedsEnabled", config.deedsEnabled());
    section.addProperty("deedChance", config.deedChance());
    section.addProperty("skeletonKeyEnabled", config.skeletonKeyEnabled());
    return section;
  }

  static VaultConfig read(final JsonObject object) {
    return new VaultConfig(
        readBoolean(object, "vaultsEnabled", VaultConfig.DEFAULT_VAULTS_ENABLED),
        readBoolean(object, "waystationEnabled", VaultConfig.DEFAULT_WAYSTATION_ENABLED),
        readBoolean(object, "customsHouseEnabled", VaultConfig.DEFAULT_CUSTOMS_HOUSE_ENABLED),
        readBoolean(object, "mintEnabled", VaultConfig.DEFAULT_MINT_ENABLED),
        readBoolean(object, "bankEnabled", VaultConfig.DEFAULT_BANK_ENABLED),
        readBoolean(object, "deepReserveEnabled", VaultConfig.DEFAULT_DEEP_RESERVE_ENABLED),
        readBoolean(object, "blackTreasuryEnabled", VaultConfig.DEFAULT_BLACK_TREASURY_ENABLED),
        readInt(object, "vaultRarity", VaultConfig.DEFAULT_VAULT_RARITY),
        readInt(object, "waystationRarity", VaultConfig.DEFAULT_WAYSTATION_RARITY),
        readInt(object, "customsHouseRarity", VaultConfig.DEFAULT_CUSTOMS_HOUSE_RARITY),
        readInt(object, "mintRarity", VaultConfig.DEFAULT_MINT_RARITY),
        readInt(object, "bankRarity", VaultConfig.DEFAULT_BANK_RARITY),
        readInt(object, "deepReserveRarity", VaultConfig.DEFAULT_DEEP_RESERVE_RARITY),
        readInt(object, "blackTreasuryRarity", VaultConfig.DEFAULT_BLACK_TREASURY_RARITY),
        readInt(object, "heatStirring", VaultConfig.DEFAULT_HEAT_STIRRING),
        readInt(object, "heatAlarm", VaultConfig.DEFAULT_HEAT_ALARM),
        readInt(object, "heatFailsafe", VaultConfig.DEFAULT_HEAT_FAILSAFE),
        readInt(object, "heatResetMinutes", VaultConfig.DEFAULT_HEAT_RESET_MINUTES),
        readInt(object, "disconnectHoldMinutes", VaultConfig.DEFAULT_DISCONNECT_HOLD_MINUTES),
        readInt(object, "sealsPerReserve", VaultConfig.DEFAULT_SEALS_PER_RESERVE),
        readInt(object, "heatGain", VaultConfig.DEFAULT_HEAT_GAIN),
        readInt(object, "heatCooling", VaultConfig.DEFAULT_HEAT_COOLING),
        readInt(object, "enemyScale", VaultConfig.DEFAULT_ENEMY_SCALE),
        readBoolean(object, "failsafesEnabled", VaultConfig.DEFAULT_FAILSAFES_ENABLED),
        readInt(object, "failsafeWarningSeconds", VaultConfig.DEFAULT_FAILSAFE_WARNING_SECONDS),
        readBoolean(
            object, "failsafeLavaDestroysItems", VaultConfig.DEFAULT_FAILSAFE_LAVA_DESTROYS_ITEMS),
        readInt(object, "rearmDays", VaultConfig.DEFAULT_REARM_DAYS),
        readBoolean(object, "perPlayerLoot", VaultConfig.DEFAULT_PER_PLAYER_LOOT),
        readInt(object, "vaultLootScale", VaultConfig.DEFAULT_VAULT_LOOT_SCALE),
        readBoolean(object, "drillEnabled", VaultConfig.DEFAULT_DRILL_ENABLED),
        readInt(object, "drillSeconds", VaultConfig.DEFAULT_DRILL_SECONDS),
        readInt(object, "sealsRequired", VaultConfig.DEFAULT_SEALS_REQUIRED),
        readBoolean(object, "deedsEnabled", VaultConfig.DEFAULT_DEEDS_ENABLED),
        readInt(object, "deedChance", VaultConfig.DEFAULT_DEED_CHANCE),
        readBoolean(object, "skeletonKeyEnabled", VaultConfig.DEFAULT_SKELETON_KEY_ENABLED));
  }
}
