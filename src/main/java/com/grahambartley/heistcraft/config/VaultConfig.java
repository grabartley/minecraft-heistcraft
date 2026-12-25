package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record VaultConfig(
    boolean vaultsEnabled,
    boolean waystationEnabled,
    boolean customsHouseEnabled,
    boolean mintEnabled,
    boolean bankEnabled,
    boolean deepReserveEnabled,
    boolean blackTreasuryEnabled,
    int vaultRarity,
    int waystationRarity,
    int customsHouseRarity,
    int mintRarity,
    int bankRarity,
    int deepReserveRarity,
    int blackTreasuryRarity,
    int heatStirring,
    int heatAlarm,
    int heatFailsafe,
    int heatResetMinutes,
    int disconnectHoldMinutes,
    int sealsPerReserve,
    int heatGain,
    int heatCooling,
    int enemyScale,
    boolean failsafesEnabled,
    int failsafeWarningSeconds,
    boolean failsafeLavaDestroysItems,
    int rearmDays,
    boolean perPlayerLoot,
    int vaultLootScale,
    boolean drillEnabled,
    int drillSeconds,
    int sealsRequired,
    boolean deedsEnabled,
    int deedChance,
    boolean skeletonKeyEnabled) {

  private static final String BANDS_OUT_OF_ORDER = "heistcraft.bounds.heat_bands_out_of_order";

  public static final Setting<Boolean> VAULTS_ENABLED = Setting.bool("vaultsEnabled", true);
  public static final Setting<Boolean> WAYSTATION_ENABLED = Setting.bool("waystationEnabled", true);
  public static final Setting<Boolean> CUSTOMS_HOUSE_ENABLED =
      Setting.bool("customsHouseEnabled", true);
  public static final Setting<Boolean> MINT_ENABLED = Setting.bool("mintEnabled", true);
  public static final Setting<Boolean> BANK_ENABLED = Setting.bool("bankEnabled", true);
  public static final Setting<Boolean> DEEP_RESERVE_ENABLED =
      Setting.bool("deepReserveEnabled", true);
  public static final Setting<Boolean> BLACK_TREASURY_ENABLED =
      Setting.bool("blackTreasuryEnabled", true);
  public static final Setting<Integer> VAULT_RARITY =
      Setting.integer("vaultRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> WAYSTATION_RARITY =
      Setting.integer("waystationRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> CUSTOMS_HOUSE_RARITY =
      Setting.integer("customsHouseRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> MINT_RARITY =
      Setting.integer("mintRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> BANK_RARITY =
      Setting.integer("bankRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> DEEP_RESERVE_RARITY =
      Setting.integer("deepReserveRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> BLACK_TREASURY_RARITY =
      Setting.integer("blackTreasuryRarity", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> HEAT_STIRRING =
      Setting.integer("heatStirring", 25, 1, 100)
          .rule(VaultConfig::bandsInOrder, BANDS_OUT_OF_ORDER, VaultConfig::defaultBands);
  public static final Setting<Integer> HEAT_ALARM =
      Setting.integer("heatAlarm", 60, 1, 100)
          .rule(VaultConfig::bandsInOrder, BANDS_OUT_OF_ORDER, VaultConfig::defaultBands);
  public static final Setting<Integer> HEAT_FAILSAFE =
      Setting.integer("heatFailsafe", 90, 1, 100)
          .rule(VaultConfig::bandsInOrder, BANDS_OUT_OF_ORDER, VaultConfig::defaultBands);
  public static final Setting<Integer> HEAT_RESET_MINUTES =
      Setting.integer("heatResetMinutes", 5, 1, 60).unit(SettingUnit.MINUTES);
  public static final Setting<Integer> DISCONNECT_HOLD_MINUTES =
      Setting.integer("disconnectHoldMinutes", 60, 0, 240).unit(SettingUnit.MINUTES);
  public static final Setting<Integer> SEALS_PER_RESERVE =
      Setting.integer("sealsPerReserve", 1, 1, 3);
  public static final Setting<Integer> HEAT_GAIN =
      Setting.integer("heatGain", 100, 10, 500).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> HEAT_COOLING =
      Setting.integer("heatCooling", 100, 0, 500).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> ENEMY_SCALE =
      Setting.integer("enemyScale", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> FAILSAFES_ENABLED = Setting.bool("failsafesEnabled", true);
  public static final Setting<Integer> FAILSAFE_WARNING_SECONDS =
      Setting.integer("failsafeWarningSeconds", 30, 5, 120).unit(SettingUnit.SECONDS);
  public static final Setting<Boolean> FAILSAFE_LAVA_DESTROYS_ITEMS =
      Setting.bool("failsafeLavaDestroysItems", true);
  public static final Setting<Integer> REARM_DAYS =
      Setting.integer("rearmDays", 7, 0, 100).unit(SettingUnit.DAYS);
  public static final Setting<Boolean> PER_PLAYER_LOOT = Setting.bool("perPlayerLoot", true);
  public static final Setting<Integer> VAULT_LOOT_SCALE =
      Setting.integer("vaultLootScale", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> DRILL_ENABLED = Setting.bool("drillEnabled", true);
  public static final Setting<Integer> DRILL_SECONDS =
      Setting.integer("drillSeconds", 180, 30, 600).unit(SettingUnit.SECONDS);
  public static final Setting<Integer> SEALS_REQUIRED = Setting.integer("sealsRequired", 3, 1, 9);
  public static final Setting<Boolean> DEEDS_ENABLED = Setting.bool("deedsEnabled", true);
  public static final Setting<Integer> DEED_CHANCE =
      Setting.integer("deedChance", 5, 0, 100).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> SKELETON_KEY_ENABLED =
      Setting.bool("skeletonKeyEnabled", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "vaults",
          VAULTS_ENABLED,
          WAYSTATION_ENABLED,
          CUSTOMS_HOUSE_ENABLED,
          MINT_ENABLED,
          BANK_ENABLED,
          DEEP_RESERVE_ENABLED,
          BLACK_TREASURY_ENABLED,
          VAULT_RARITY,
          WAYSTATION_RARITY,
          CUSTOMS_HOUSE_RARITY,
          MINT_RARITY,
          BANK_RARITY,
          DEEP_RESERVE_RARITY,
          BLACK_TREASURY_RARITY,
          HEAT_STIRRING,
          HEAT_ALARM,
          HEAT_FAILSAFE,
          HEAT_RESET_MINUTES,
          DISCONNECT_HOLD_MINUTES,
          SEALS_PER_RESERVE,
          HEAT_GAIN,
          HEAT_COOLING,
          ENEMY_SCALE,
          FAILSAFES_ENABLED,
          FAILSAFE_WARNING_SECONDS,
          FAILSAFE_LAVA_DESTROYS_ITEMS,
          REARM_DAYS,
          PER_PLAYER_LOOT,
          VAULT_LOOT_SCALE,
          DRILL_ENABLED,
          DRILL_SECONDS,
          SEALS_REQUIRED,
          DEEDS_ENABLED,
          DEED_CHANCE,
          SKELETON_KEY_ENABLED);

  public static final VaultConfig DEFAULT = from(Setting::defaultValue);

  static VaultConfig from(final SettingReader settings) {
    return new VaultConfig(
        settings.get(VAULTS_ENABLED),
        settings.get(WAYSTATION_ENABLED),
        settings.get(CUSTOMS_HOUSE_ENABLED),
        settings.get(MINT_ENABLED),
        settings.get(BANK_ENABLED),
        settings.get(DEEP_RESERVE_ENABLED),
        settings.get(BLACK_TREASURY_ENABLED),
        settings.get(VAULT_RARITY),
        settings.get(WAYSTATION_RARITY),
        settings.get(CUSTOMS_HOUSE_RARITY),
        settings.get(MINT_RARITY),
        settings.get(BANK_RARITY),
        settings.get(DEEP_RESERVE_RARITY),
        settings.get(BLACK_TREASURY_RARITY),
        settings.get(HEAT_STIRRING),
        settings.get(HEAT_ALARM),
        settings.get(HEAT_FAILSAFE),
        settings.get(HEAT_RESET_MINUTES),
        settings.get(DISCONNECT_HOLD_MINUTES),
        settings.get(SEALS_PER_RESERVE),
        settings.get(HEAT_GAIN),
        settings.get(HEAT_COOLING),
        settings.get(ENEMY_SCALE),
        settings.get(FAILSAFES_ENABLED),
        settings.get(FAILSAFE_WARNING_SECONDS),
        settings.get(FAILSAFE_LAVA_DESTROYS_ITEMS),
        settings.get(REARM_DAYS),
        settings.get(PER_PLAYER_LOOT),
        settings.get(VAULT_LOOT_SCALE),
        settings.get(DRILL_ENABLED),
        settings.get(DRILL_SECONDS),
        settings.get(SEALS_REQUIRED),
        settings.get(DEEDS_ENABLED),
        settings.get(DEED_CHANCE),
        settings.get(SKELETON_KEY_ENABLED));
  }

  private static boolean bandsInOrder(final ConfigValues values) {
    return values.get(HEAT_STIRRING) < values.get(HEAT_ALARM)
        && values.get(HEAT_ALARM) < values.get(HEAT_FAILSAFE);
  }

  private static ConfigValues defaultBands(final ConfigValues values) {
    return values
        .with(HEAT_STIRRING, HEAT_STIRRING.defaultValue())
        .with(HEAT_ALARM, HEAT_ALARM.defaultValue())
        .with(HEAT_FAILSAFE, HEAT_FAILSAFE.defaultValue());
  }
}
