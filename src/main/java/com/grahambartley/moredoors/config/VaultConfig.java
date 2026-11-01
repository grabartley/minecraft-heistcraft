package com.grahambartley.moredoors.config;

import java.util.Optional;
import java.util.function.Consumer;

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

  public static final boolean DEFAULT_VAULTS_ENABLED = false;
  public static final boolean DEFAULT_WAYSTATION_ENABLED = true;
  public static final boolean DEFAULT_CUSTOMS_HOUSE_ENABLED = true;
  public static final boolean DEFAULT_MINT_ENABLED = true;
  public static final boolean DEFAULT_BANK_ENABLED = true;
  public static final boolean DEFAULT_DEEP_RESERVE_ENABLED = true;
  public static final boolean DEFAULT_BLACK_TREASURY_ENABLED = true;
  public static final int DEFAULT_VAULT_RARITY = 100;
  public static final int LOWEST_VAULT_RARITY = 25;
  public static final int HIGHEST_VAULT_RARITY = 400;
  public static final int DEFAULT_WAYSTATION_RARITY = 100;
  public static final int LOWEST_WAYSTATION_RARITY = 25;
  public static final int HIGHEST_WAYSTATION_RARITY = 400;
  public static final int DEFAULT_CUSTOMS_HOUSE_RARITY = 100;
  public static final int LOWEST_CUSTOMS_HOUSE_RARITY = 25;
  public static final int HIGHEST_CUSTOMS_HOUSE_RARITY = 400;
  public static final int DEFAULT_MINT_RARITY = 100;
  public static final int LOWEST_MINT_RARITY = 25;
  public static final int HIGHEST_MINT_RARITY = 400;
  public static final int DEFAULT_BANK_RARITY = 100;
  public static final int LOWEST_BANK_RARITY = 25;
  public static final int HIGHEST_BANK_RARITY = 400;
  public static final int DEFAULT_DEEP_RESERVE_RARITY = 100;
  public static final int LOWEST_DEEP_RESERVE_RARITY = 25;
  public static final int HIGHEST_DEEP_RESERVE_RARITY = 400;
  public static final int DEFAULT_BLACK_TREASURY_RARITY = 100;
  public static final int LOWEST_BLACK_TREASURY_RARITY = 25;
  public static final int HIGHEST_BLACK_TREASURY_RARITY = 400;
  public static final int DEFAULT_HEAT_STIRRING = 25;
  public static final int LOWEST_HEAT_STIRRING = 1;
  public static final int HIGHEST_HEAT_STIRRING = 100;
  public static final int DEFAULT_HEAT_ALARM = 60;
  public static final int LOWEST_HEAT_ALARM = 1;
  public static final int HIGHEST_HEAT_ALARM = 100;
  public static final int DEFAULT_HEAT_FAILSAFE = 90;
  public static final int LOWEST_HEAT_FAILSAFE = 1;
  public static final int HIGHEST_HEAT_FAILSAFE = 100;
  public static final int DEFAULT_HEAT_RESET_MINUTES = 5;
  public static final int LOWEST_HEAT_RESET_MINUTES = 1;
  public static final int HIGHEST_HEAT_RESET_MINUTES = 60;
  public static final int DEFAULT_DISCONNECT_HOLD_MINUTES = 60;
  public static final int LOWEST_DISCONNECT_HOLD_MINUTES = 0;
  public static final int HIGHEST_DISCONNECT_HOLD_MINUTES = 240;
  public static final int DEFAULT_SEALS_PER_RESERVE = 1;
  public static final int LOWEST_SEALS_PER_RESERVE = 1;
  public static final int HIGHEST_SEALS_PER_RESERVE = 3;
  public static final int DEFAULT_HEAT_GAIN = 100;
  public static final int LOWEST_HEAT_GAIN = 10;
  public static final int HIGHEST_HEAT_GAIN = 500;
  public static final int DEFAULT_HEAT_COOLING = 100;
  public static final int LOWEST_HEAT_COOLING = 0;
  public static final int HIGHEST_HEAT_COOLING = 500;
  public static final int DEFAULT_ENEMY_SCALE = 100;
  public static final int LOWEST_ENEMY_SCALE = 25;
  public static final int HIGHEST_ENEMY_SCALE = 400;
  public static final boolean DEFAULT_FAILSAFES_ENABLED = true;
  public static final int DEFAULT_FAILSAFE_WARNING_SECONDS = 30;
  public static final int LOWEST_FAILSAFE_WARNING_SECONDS = 5;
  public static final int HIGHEST_FAILSAFE_WARNING_SECONDS = 120;
  public static final boolean DEFAULT_FAILSAFE_LAVA_DESTROYS_ITEMS = true;
  public static final int DEFAULT_REARM_DAYS = 7;
  public static final int LOWEST_REARM_DAYS = 0;
  public static final int HIGHEST_REARM_DAYS = 100;
  public static final boolean DEFAULT_PER_PLAYER_LOOT = true;
  public static final int DEFAULT_VAULT_LOOT_SCALE = 100;
  public static final int LOWEST_VAULT_LOOT_SCALE = 25;
  public static final int HIGHEST_VAULT_LOOT_SCALE = 400;
  public static final boolean DEFAULT_DRILL_ENABLED = true;
  public static final int DEFAULT_DRILL_SECONDS = 180;
  public static final int LOWEST_DRILL_SECONDS = 30;
  public static final int HIGHEST_DRILL_SECONDS = 600;
  public static final int DEFAULT_SEALS_REQUIRED = 3;
  public static final int LOWEST_SEALS_REQUIRED = 1;
  public static final int HIGHEST_SEALS_REQUIRED = 9;
  public static final boolean DEFAULT_DEEDS_ENABLED = true;
  public static final int DEFAULT_DEED_CHANCE = 5;
  public static final int LOWEST_DEED_CHANCE = 0;
  public static final int HIGHEST_DEED_CHANCE = 100;
  public static final boolean DEFAULT_SKELETON_KEY_ENABLED = true;

  public static final VaultConfig DEFAULT =
      new VaultConfig(
          DEFAULT_VAULTS_ENABLED,
          DEFAULT_WAYSTATION_ENABLED,
          DEFAULT_CUSTOMS_HOUSE_ENABLED,
          DEFAULT_MINT_ENABLED,
          DEFAULT_BANK_ENABLED,
          DEFAULT_DEEP_RESERVE_ENABLED,
          DEFAULT_BLACK_TREASURY_ENABLED,
          DEFAULT_VAULT_RARITY,
          DEFAULT_WAYSTATION_RARITY,
          DEFAULT_CUSTOMS_HOUSE_RARITY,
          DEFAULT_MINT_RARITY,
          DEFAULT_BANK_RARITY,
          DEFAULT_DEEP_RESERVE_RARITY,
          DEFAULT_BLACK_TREASURY_RARITY,
          DEFAULT_HEAT_STIRRING,
          DEFAULT_HEAT_ALARM,
          DEFAULT_HEAT_FAILSAFE,
          DEFAULT_HEAT_RESET_MINUTES,
          DEFAULT_DISCONNECT_HOLD_MINUTES,
          DEFAULT_SEALS_PER_RESERVE,
          DEFAULT_HEAT_GAIN,
          DEFAULT_HEAT_COOLING,
          DEFAULT_ENEMY_SCALE,
          DEFAULT_FAILSAFES_ENABLED,
          DEFAULT_FAILSAFE_WARNING_SECONDS,
          DEFAULT_FAILSAFE_LAVA_DESTROYS_ITEMS,
          DEFAULT_REARM_DAYS,
          DEFAULT_PER_PLAYER_LOOT,
          DEFAULT_VAULT_LOOT_SCALE,
          DEFAULT_DRILL_ENABLED,
          DEFAULT_DRILL_SECONDS,
          DEFAULT_SEALS_REQUIRED,
          DEFAULT_DEEDS_ENABLED,
          DEFAULT_DEED_CHANCE,
          DEFAULT_SKELETON_KEY_ENABLED);

  public VaultConfig {
    vaultRarity = Math.clamp(vaultRarity, LOWEST_VAULT_RARITY, HIGHEST_VAULT_RARITY);
    waystationRarity =
        Math.clamp(waystationRarity, LOWEST_WAYSTATION_RARITY, HIGHEST_WAYSTATION_RARITY);
    customsHouseRarity =
        Math.clamp(customsHouseRarity, LOWEST_CUSTOMS_HOUSE_RARITY, HIGHEST_CUSTOMS_HOUSE_RARITY);
    mintRarity = Math.clamp(mintRarity, LOWEST_MINT_RARITY, HIGHEST_MINT_RARITY);
    bankRarity = Math.clamp(bankRarity, LOWEST_BANK_RARITY, HIGHEST_BANK_RARITY);
    deepReserveRarity =
        Math.clamp(deepReserveRarity, LOWEST_DEEP_RESERVE_RARITY, HIGHEST_DEEP_RESERVE_RARITY);
    blackTreasuryRarity =
        Math.clamp(
            blackTreasuryRarity, LOWEST_BLACK_TREASURY_RARITY, HIGHEST_BLACK_TREASURY_RARITY);
    heatStirring = Math.clamp(heatStirring, LOWEST_HEAT_STIRRING, HIGHEST_HEAT_STIRRING);
    heatAlarm = Math.clamp(heatAlarm, LOWEST_HEAT_ALARM, HIGHEST_HEAT_ALARM);
    heatFailsafe = Math.clamp(heatFailsafe, LOWEST_HEAT_FAILSAFE, HIGHEST_HEAT_FAILSAFE);
    heatResetMinutes =
        Math.clamp(heatResetMinutes, LOWEST_HEAT_RESET_MINUTES, HIGHEST_HEAT_RESET_MINUTES);
    disconnectHoldMinutes =
        Math.clamp(
            disconnectHoldMinutes, LOWEST_DISCONNECT_HOLD_MINUTES, HIGHEST_DISCONNECT_HOLD_MINUTES);
    sealsPerReserve =
        Math.clamp(sealsPerReserve, LOWEST_SEALS_PER_RESERVE, HIGHEST_SEALS_PER_RESERVE);
    heatGain = Math.clamp(heatGain, LOWEST_HEAT_GAIN, HIGHEST_HEAT_GAIN);
    heatCooling = Math.clamp(heatCooling, LOWEST_HEAT_COOLING, HIGHEST_HEAT_COOLING);
    enemyScale = Math.clamp(enemyScale, LOWEST_ENEMY_SCALE, HIGHEST_ENEMY_SCALE);
    failsafeWarningSeconds =
        Math.clamp(
            failsafeWarningSeconds,
            LOWEST_FAILSAFE_WARNING_SECONDS,
            HIGHEST_FAILSAFE_WARNING_SECONDS);
    rearmDays = Math.clamp(rearmDays, LOWEST_REARM_DAYS, HIGHEST_REARM_DAYS);
    vaultLootScale = Math.clamp(vaultLootScale, LOWEST_VAULT_LOOT_SCALE, HIGHEST_VAULT_LOOT_SCALE);
    drillSeconds = Math.clamp(drillSeconds, LOWEST_DRILL_SECONDS, HIGHEST_DRILL_SECONDS);
    sealsRequired = Math.clamp(sealsRequired, LOWEST_SEALS_REQUIRED, HIGHEST_SEALS_REQUIRED);
    deedChance = Math.clamp(deedChance, LOWEST_DEED_CHANCE, HIGHEST_DEED_CHANCE);
    if (heatStirring >= heatAlarm || heatAlarm >= heatFailsafe) {
      heatStirring = DEFAULT_HEAT_STIRRING;
      heatAlarm = DEFAULT_HEAT_ALARM;
      heatFailsafe = DEFAULT_HEAT_FAILSAFE;
    }
  }

  public static Optional<BoundsViolation> violationOf(
      final int stirring, final int alarm, final int failsafe) {
    return stirring < alarm && alarm < failsafe
        ? Optional.empty()
        : Optional.of(BoundsViolation.HEAT_BANDS_OUT_OF_ORDER);
  }

  public VaultConfig withVaultsEnabled(final boolean updated) {
    return edited(edit -> edit.vaultsEnabled = updated);
  }

  public VaultConfig withWaystationEnabled(final boolean updated) {
    return edited(edit -> edit.waystationEnabled = updated);
  }

  public VaultConfig withCustomsHouseEnabled(final boolean updated) {
    return edited(edit -> edit.customsHouseEnabled = updated);
  }

  public VaultConfig withMintEnabled(final boolean updated) {
    return edited(edit -> edit.mintEnabled = updated);
  }

  public VaultConfig withBankEnabled(final boolean updated) {
    return edited(edit -> edit.bankEnabled = updated);
  }

  public VaultConfig withDeepReserveEnabled(final boolean updated) {
    return edited(edit -> edit.deepReserveEnabled = updated);
  }

  public VaultConfig withBlackTreasuryEnabled(final boolean updated) {
    return edited(edit -> edit.blackTreasuryEnabled = updated);
  }

  public VaultConfig withVaultRarity(final int updated) {
    return edited(edit -> edit.vaultRarity = updated);
  }

  public VaultConfig withWaystationRarity(final int updated) {
    return edited(edit -> edit.waystationRarity = updated);
  }

  public VaultConfig withCustomsHouseRarity(final int updated) {
    return edited(edit -> edit.customsHouseRarity = updated);
  }

  public VaultConfig withMintRarity(final int updated) {
    return edited(edit -> edit.mintRarity = updated);
  }

  public VaultConfig withBankRarity(final int updated) {
    return edited(edit -> edit.bankRarity = updated);
  }

  public VaultConfig withDeepReserveRarity(final int updated) {
    return edited(edit -> edit.deepReserveRarity = updated);
  }

  public VaultConfig withBlackTreasuryRarity(final int updated) {
    return edited(edit -> edit.blackTreasuryRarity = updated);
  }

  public VaultConfig withHeatStirring(final int updated) {
    return edited(edit -> edit.heatStirring = updated);
  }

  public VaultConfig withHeatAlarm(final int updated) {
    return edited(edit -> edit.heatAlarm = updated);
  }

  public VaultConfig withHeatFailsafe(final int updated) {
    return edited(edit -> edit.heatFailsafe = updated);
  }

  public VaultConfig withHeatResetMinutes(final int updated) {
    return edited(edit -> edit.heatResetMinutes = updated);
  }

  public VaultConfig withDisconnectHoldMinutes(final int updated) {
    return edited(edit -> edit.disconnectHoldMinutes = updated);
  }

  public VaultConfig withSealsPerReserve(final int updated) {
    return edited(edit -> edit.sealsPerReserve = updated);
  }

  public VaultConfig withHeatGain(final int updated) {
    return edited(edit -> edit.heatGain = updated);
  }

  public VaultConfig withHeatCooling(final int updated) {
    return edited(edit -> edit.heatCooling = updated);
  }

  public VaultConfig withEnemyScale(final int updated) {
    return edited(edit -> edit.enemyScale = updated);
  }

  public VaultConfig withFailsafesEnabled(final boolean updated) {
    return edited(edit -> edit.failsafesEnabled = updated);
  }

  public VaultConfig withFailsafeWarningSeconds(final int updated) {
    return edited(edit -> edit.failsafeWarningSeconds = updated);
  }

  public VaultConfig withFailsafeLavaDestroysItems(final boolean updated) {
    return edited(edit -> edit.failsafeLavaDestroysItems = updated);
  }

  public VaultConfig withRearmDays(final int updated) {
    return edited(edit -> edit.rearmDays = updated);
  }

  public VaultConfig withPerPlayerLoot(final boolean updated) {
    return edited(edit -> edit.perPlayerLoot = updated);
  }

  public VaultConfig withVaultLootScale(final int updated) {
    return edited(edit -> edit.vaultLootScale = updated);
  }

  public VaultConfig withDrillEnabled(final boolean updated) {
    return edited(edit -> edit.drillEnabled = updated);
  }

  public VaultConfig withDrillSeconds(final int updated) {
    return edited(edit -> edit.drillSeconds = updated);
  }

  public VaultConfig withSealsRequired(final int updated) {
    return edited(edit -> edit.sealsRequired = updated);
  }

  public VaultConfig withDeedsEnabled(final boolean updated) {
    return edited(edit -> edit.deedsEnabled = updated);
  }

  public VaultConfig withDeedChance(final int updated) {
    return edited(edit -> edit.deedChance = updated);
  }

  public VaultConfig withSkeletonKeyEnabled(final boolean updated) {
    return edited(edit -> edit.skeletonKeyEnabled = updated);
  }

  private VaultConfig edited(final Consumer<Edit> change) {
    final Edit edit = new Edit(this);
    change.accept(edit);
    return edit.finished();
  }

  private static final class Edit {

    private boolean vaultsEnabled;
    private boolean waystationEnabled;
    private boolean customsHouseEnabled;
    private boolean mintEnabled;
    private boolean bankEnabled;
    private boolean deepReserveEnabled;
    private boolean blackTreasuryEnabled;
    private int vaultRarity;
    private int waystationRarity;
    private int customsHouseRarity;
    private int mintRarity;
    private int bankRarity;
    private int deepReserveRarity;
    private int blackTreasuryRarity;
    private int heatStirring;
    private int heatAlarm;
    private int heatFailsafe;
    private int heatResetMinutes;
    private int disconnectHoldMinutes;
    private int sealsPerReserve;
    private int heatGain;
    private int heatCooling;
    private int enemyScale;
    private boolean failsafesEnabled;
    private int failsafeWarningSeconds;
    private boolean failsafeLavaDestroysItems;
    private int rearmDays;
    private boolean perPlayerLoot;
    private int vaultLootScale;
    private boolean drillEnabled;
    private int drillSeconds;
    private int sealsRequired;
    private boolean deedsEnabled;
    private int deedChance;
    private boolean skeletonKeyEnabled;

    private Edit(final VaultConfig config) {
      vaultsEnabled = config.vaultsEnabled;
      waystationEnabled = config.waystationEnabled;
      customsHouseEnabled = config.customsHouseEnabled;
      mintEnabled = config.mintEnabled;
      bankEnabled = config.bankEnabled;
      deepReserveEnabled = config.deepReserveEnabled;
      blackTreasuryEnabled = config.blackTreasuryEnabled;
      vaultRarity = config.vaultRarity;
      waystationRarity = config.waystationRarity;
      customsHouseRarity = config.customsHouseRarity;
      mintRarity = config.mintRarity;
      bankRarity = config.bankRarity;
      deepReserveRarity = config.deepReserveRarity;
      blackTreasuryRarity = config.blackTreasuryRarity;
      heatStirring = config.heatStirring;
      heatAlarm = config.heatAlarm;
      heatFailsafe = config.heatFailsafe;
      heatResetMinutes = config.heatResetMinutes;
      disconnectHoldMinutes = config.disconnectHoldMinutes;
      sealsPerReserve = config.sealsPerReserve;
      heatGain = config.heatGain;
      heatCooling = config.heatCooling;
      enemyScale = config.enemyScale;
      failsafesEnabled = config.failsafesEnabled;
      failsafeWarningSeconds = config.failsafeWarningSeconds;
      failsafeLavaDestroysItems = config.failsafeLavaDestroysItems;
      rearmDays = config.rearmDays;
      perPlayerLoot = config.perPlayerLoot;
      vaultLootScale = config.vaultLootScale;
      drillEnabled = config.drillEnabled;
      drillSeconds = config.drillSeconds;
      sealsRequired = config.sealsRequired;
      deedsEnabled = config.deedsEnabled;
      deedChance = config.deedChance;
      skeletonKeyEnabled = config.skeletonKeyEnabled;
    }

    private VaultConfig finished() {
      return new VaultConfig(
          vaultsEnabled,
          waystationEnabled,
          customsHouseEnabled,
          mintEnabled,
          bankEnabled,
          deepReserveEnabled,
          blackTreasuryEnabled,
          vaultRarity,
          waystationRarity,
          customsHouseRarity,
          mintRarity,
          bankRarity,
          deepReserveRarity,
          blackTreasuryRarity,
          heatStirring,
          heatAlarm,
          heatFailsafe,
          heatResetMinutes,
          disconnectHoldMinutes,
          sealsPerReserve,
          heatGain,
          heatCooling,
          enemyScale,
          failsafesEnabled,
          failsafeWarningSeconds,
          failsafeLavaDestroysItems,
          rearmDays,
          perPlayerLoot,
          vaultLootScale,
          drillEnabled,
          drillSeconds,
          sealsRequired,
          deedsEnabled,
          deedChance,
          skeletonKeyEnabled);
    }
  }
}
