package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.BoundsViolation;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import java.util.List;

public final class VaultOptions {

  public static final String SECTION = "vaults";
  public static final String VAULTS_ENABLED = OptionIds.of(SECTION, "vaultsEnabled");
  public static final String WAYSTATION_ENABLED = OptionIds.of(SECTION, "waystationEnabled");
  public static final String CUSTOMS_HOUSE_ENABLED = OptionIds.of(SECTION, "customsHouseEnabled");
  public static final String MINT_ENABLED = OptionIds.of(SECTION, "mintEnabled");
  public static final String BANK_ENABLED = OptionIds.of(SECTION, "bankEnabled");
  public static final String DEEP_RESERVE_ENABLED = OptionIds.of(SECTION, "deepReserveEnabled");
  public static final String BLACK_TREASURY_ENABLED = OptionIds.of(SECTION, "blackTreasuryEnabled");
  public static final String VAULT_RARITY = OptionIds.of(SECTION, "vaultRarity");
  public static final String WAYSTATION_RARITY = OptionIds.of(SECTION, "waystationRarity");
  public static final String CUSTOMS_HOUSE_RARITY = OptionIds.of(SECTION, "customsHouseRarity");
  public static final String MINT_RARITY = OptionIds.of(SECTION, "mintRarity");
  public static final String BANK_RARITY = OptionIds.of(SECTION, "bankRarity");
  public static final String DEEP_RESERVE_RARITY = OptionIds.of(SECTION, "deepReserveRarity");
  public static final String BLACK_TREASURY_RARITY = OptionIds.of(SECTION, "blackTreasuryRarity");
  public static final String HEAT_STIRRING = OptionIds.of(SECTION, "heatStirring");
  public static final String HEAT_ALARM = OptionIds.of(SECTION, "heatAlarm");
  public static final String HEAT_FAILSAFE = OptionIds.of(SECTION, "heatFailsafe");
  public static final String HEAT_RESET_MINUTES = OptionIds.of(SECTION, "heatResetMinutes");
  public static final String DISCONNECT_HOLD_MINUTES =
      OptionIds.of(SECTION, "disconnectHoldMinutes");
  public static final String SEALS_PER_RESERVE = OptionIds.of(SECTION, "sealsPerReserve");
  public static final String HEAT_GAIN = OptionIds.of(SECTION, "heatGain");
  public static final String HEAT_COOLING = OptionIds.of(SECTION, "heatCooling");
  public static final String ENEMY_SCALE = OptionIds.of(SECTION, "enemyScale");
  public static final String FAILSAFES_ENABLED = OptionIds.of(SECTION, "failsafesEnabled");
  public static final String FAILSAFE_WARNING_SECONDS =
      OptionIds.of(SECTION, "failsafeWarningSeconds");
  public static final String FAILSAFE_LAVA_DESTROYS_ITEMS =
      OptionIds.of(SECTION, "failsafeLavaDestroysItems");
  public static final String REARM_DAYS = OptionIds.of(SECTION, "rearmDays");
  public static final String PER_PLAYER_LOOT = OptionIds.of(SECTION, "perPlayerLoot");
  public static final String VAULT_LOOT_SCALE = OptionIds.of(SECTION, "vaultLootScale");
  public static final String DRILL_ENABLED = OptionIds.of(SECTION, "drillEnabled");
  public static final String DRILL_SECONDS = OptionIds.of(SECTION, "drillSeconds");
  public static final String SEALS_REQUIRED = OptionIds.of(SECTION, "sealsRequired");
  public static final String DEEDS_ENABLED = OptionIds.of(SECTION, "deedsEnabled");
  public static final String DEED_CHANCE = OptionIds.of(SECTION, "deedChance");
  public static final String SKELETON_KEY_ENABLED = OptionIds.of(SECTION, "skeletonKeyEnabled");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              VAULTS_ENABLED,
              config -> config.vaults().vaultsEnabled(),
              (config, value) -> config.withVaults(config.vaults().withVaultsEnabled(value))),
          new BooleanOption<>(
              WAYSTATION_ENABLED,
              config -> config.vaults().waystationEnabled(),
              (config, value) -> config.withVaults(config.vaults().withWaystationEnabled(value))),
          new BooleanOption<>(
              CUSTOMS_HOUSE_ENABLED,
              config -> config.vaults().customsHouseEnabled(),
              (config, value) -> config.withVaults(config.vaults().withCustomsHouseEnabled(value))),
          new BooleanOption<>(
              MINT_ENABLED,
              config -> config.vaults().mintEnabled(),
              (config, value) -> config.withVaults(config.vaults().withMintEnabled(value))),
          new BooleanOption<>(
              BANK_ENABLED,
              config -> config.vaults().bankEnabled(),
              (config, value) -> config.withVaults(config.vaults().withBankEnabled(value))),
          new BooleanOption<>(
              DEEP_RESERVE_ENABLED,
              config -> config.vaults().deepReserveEnabled(),
              (config, value) -> config.withVaults(config.vaults().withDeepReserveEnabled(value))),
          new BooleanOption<>(
              BLACK_TREASURY_ENABLED,
              config -> config.vaults().blackTreasuryEnabled(),
              (config, value) ->
                  config.withVaults(config.vaults().withBlackTreasuryEnabled(value))),
          new IntOption<>(
              VAULT_RARITY,
              VaultConfig.LOWEST_VAULT_RARITY,
              VaultConfig.HIGHEST_VAULT_RARITY,
              config -> config.vaults().vaultRarity(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withVaultRarity(value)))),
          new IntOption<>(
              WAYSTATION_RARITY,
              VaultConfig.LOWEST_WAYSTATION_RARITY,
              VaultConfig.HIGHEST_WAYSTATION_RARITY,
              config -> config.vaults().waystationRarity(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withWaystationRarity(value)))),
          new IntOption<>(
              CUSTOMS_HOUSE_RARITY,
              VaultConfig.LOWEST_CUSTOMS_HOUSE_RARITY,
              VaultConfig.HIGHEST_CUSTOMS_HOUSE_RARITY,
              config -> config.vaults().customsHouseRarity(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withCustomsHouseRarity(value)))),
          new IntOption<>(
              MINT_RARITY,
              VaultConfig.LOWEST_MINT_RARITY,
              VaultConfig.HIGHEST_MINT_RARITY,
              config -> config.vaults().mintRarity(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withMintRarity(value)))),
          new IntOption<>(
              BANK_RARITY,
              VaultConfig.LOWEST_BANK_RARITY,
              VaultConfig.HIGHEST_BANK_RARITY,
              config -> config.vaults().bankRarity(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withBankRarity(value)))),
          new IntOption<>(
              DEEP_RESERVE_RARITY,
              VaultConfig.LOWEST_DEEP_RESERVE_RARITY,
              VaultConfig.HIGHEST_DEEP_RESERVE_RARITY,
              config -> config.vaults().deepReserveRarity(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withDeepReserveRarity(value)))),
          new IntOption<>(
              BLACK_TREASURY_RARITY,
              VaultConfig.LOWEST_BLACK_TREASURY_RARITY,
              VaultConfig.HIGHEST_BLACK_TREASURY_RARITY,
              config -> config.vaults().blackTreasuryRarity(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withBlackTreasuryRarity(value)))),
          new IntOption<>(
              HEAT_STIRRING,
              VaultConfig.LOWEST_HEAT_STIRRING,
              VaultConfig.HIGHEST_HEAT_STIRRING,
              config -> config.vaults().heatStirring(),
              (config, value) ->
                  ConfigChange.unless(
                      VaultConfig.violationOf(
                              value, config.vaults().heatAlarm(), config.vaults().heatFailsafe())
                          .map(BoundsViolation::translationKey),
                      () -> config.withVaults(config.vaults().withHeatStirring(value)))),
          new IntOption<>(
              HEAT_ALARM,
              VaultConfig.LOWEST_HEAT_ALARM,
              VaultConfig.HIGHEST_HEAT_ALARM,
              config -> config.vaults().heatAlarm(),
              (config, value) ->
                  ConfigChange.unless(
                      VaultConfig.violationOf(
                              config.vaults().heatStirring(), value, config.vaults().heatFailsafe())
                          .map(BoundsViolation::translationKey),
                      () -> config.withVaults(config.vaults().withHeatAlarm(value)))),
          new IntOption<>(
              HEAT_FAILSAFE,
              VaultConfig.LOWEST_HEAT_FAILSAFE,
              VaultConfig.HIGHEST_HEAT_FAILSAFE,
              config -> config.vaults().heatFailsafe(),
              (config, value) ->
                  ConfigChange.unless(
                      VaultConfig.violationOf(
                              config.vaults().heatStirring(), config.vaults().heatAlarm(), value)
                          .map(BoundsViolation::translationKey),
                      () -> config.withVaults(config.vaults().withHeatFailsafe(value)))),
          new IntOption<>(
              HEAT_RESET_MINUTES,
              VaultConfig.LOWEST_HEAT_RESET_MINUTES,
              VaultConfig.HIGHEST_HEAT_RESET_MINUTES,
              config -> config.vaults().heatResetMinutes(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withHeatResetMinutes(value)))),
          new IntOption<>(
              DISCONNECT_HOLD_MINUTES,
              VaultConfig.LOWEST_DISCONNECT_HOLD_MINUTES,
              VaultConfig.HIGHEST_DISCONNECT_HOLD_MINUTES,
              config -> config.vaults().disconnectHoldMinutes(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withDisconnectHoldMinutes(value)))),
          new IntOption<>(
              SEALS_PER_RESERVE,
              VaultConfig.LOWEST_SEALS_PER_RESERVE,
              VaultConfig.HIGHEST_SEALS_PER_RESERVE,
              config -> config.vaults().sealsPerReserve(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withSealsPerReserve(value)))),
          new IntOption<>(
              HEAT_GAIN,
              VaultConfig.LOWEST_HEAT_GAIN,
              VaultConfig.HIGHEST_HEAT_GAIN,
              config -> config.vaults().heatGain(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withHeatGain(value)))),
          new IntOption<>(
              HEAT_COOLING,
              VaultConfig.LOWEST_HEAT_COOLING,
              VaultConfig.HIGHEST_HEAT_COOLING,
              config -> config.vaults().heatCooling(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withHeatCooling(value)))),
          new IntOption<>(
              ENEMY_SCALE,
              VaultConfig.LOWEST_ENEMY_SCALE,
              VaultConfig.HIGHEST_ENEMY_SCALE,
              config -> config.vaults().enemyScale(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withEnemyScale(value)))),
          new BooleanOption<>(
              FAILSAFES_ENABLED,
              config -> config.vaults().failsafesEnabled(),
              (config, value) -> config.withVaults(config.vaults().withFailsafesEnabled(value))),
          new IntOption<>(
              FAILSAFE_WARNING_SECONDS,
              VaultConfig.LOWEST_FAILSAFE_WARNING_SECONDS,
              VaultConfig.HIGHEST_FAILSAFE_WARNING_SECONDS,
              config -> config.vaults().failsafeWarningSeconds(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withFailsafeWarningSeconds(value)))),
          new BooleanOption<>(
              FAILSAFE_LAVA_DESTROYS_ITEMS,
              config -> config.vaults().failsafeLavaDestroysItems(),
              (config, value) ->
                  config.withVaults(config.vaults().withFailsafeLavaDestroysItems(value))),
          new IntOption<>(
              REARM_DAYS,
              VaultConfig.LOWEST_REARM_DAYS,
              VaultConfig.HIGHEST_REARM_DAYS,
              config -> config.vaults().rearmDays(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withRearmDays(value)))),
          new BooleanOption<>(
              PER_PLAYER_LOOT,
              config -> config.vaults().perPlayerLoot(),
              (config, value) -> config.withVaults(config.vaults().withPerPlayerLoot(value))),
          new IntOption<>(
              VAULT_LOOT_SCALE,
              VaultConfig.LOWEST_VAULT_LOOT_SCALE,
              VaultConfig.HIGHEST_VAULT_LOOT_SCALE,
              config -> config.vaults().vaultLootScale(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withVaultLootScale(value)))),
          new BooleanOption<>(
              DRILL_ENABLED,
              config -> config.vaults().drillEnabled(),
              (config, value) -> config.withVaults(config.vaults().withDrillEnabled(value))),
          new IntOption<>(
              DRILL_SECONDS,
              VaultConfig.LOWEST_DRILL_SECONDS,
              VaultConfig.HIGHEST_DRILL_SECONDS,
              config -> config.vaults().drillSeconds(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withDrillSeconds(value)))),
          new IntOption<>(
              SEALS_REQUIRED,
              VaultConfig.LOWEST_SEALS_REQUIRED,
              VaultConfig.HIGHEST_SEALS_REQUIRED,
              config -> config.vaults().sealsRequired(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withVaults(config.vaults().withSealsRequired(value)))),
          new BooleanOption<>(
              DEEDS_ENABLED,
              config -> config.vaults().deedsEnabled(),
              (config, value) -> config.withVaults(config.vaults().withDeedsEnabled(value))),
          new IntOption<>(
              DEED_CHANCE,
              VaultConfig.LOWEST_DEED_CHANCE,
              VaultConfig.HIGHEST_DEED_CHANCE,
              config -> config.vaults().deedChance(),
              (config, value) ->
                  ConfigChange.accepted(config.withVaults(config.vaults().withDeedChance(value)))),
          new BooleanOption<>(
              SKELETON_KEY_ENABLED,
              config -> config.vaults().skeletonKeyEnabled(),
              (config, value) -> config.withVaults(config.vaults().withSkeletonKeyEnabled(value))));

  private static final ConfigSection<HeistCraftConfig> VAULT_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private VaultOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return VAULT_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
