package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record PickDurations(int goldTicks, int copperTicks, int ironTicks, int diamondTicks) {

  private static final String HARDER_METAL_PICKS_FASTER =
      "heistcraft.picking.harder_metal_picks_faster";

  public static final Setting<Integer> GOLD = duration(PickTier.GOLD, 40);
  public static final Setting<Integer> COPPER = duration(PickTier.COPPER, 60);
  public static final Setting<Integer> IRON = duration(PickTier.IRON, 100);
  public static final Setting<Integer> DIAMOND = duration(PickTier.DIAMOND, 160);

  public static final PickDurations DEFAULT = from(Setting::defaultValue);

  static PickDurations from(final SettingReader settings) {
    return new PickDurations(
        settings.get(GOLD), settings.get(COPPER), settings.get(IRON), settings.get(DIAMOND));
  }

  public int ticksFor(final PickTier tier) {
    return switch (tier) {
      case GOLD -> goldTicks;
      case COPPER -> copperTicks;
      case IRON -> ironTicks;
      case DIAMOND -> diamondTicks;
    };
  }

  private static Setting<Integer> duration(final PickTier tier, final int defaultTicks) {
    return Setting.integer("pickDuration." + tier.optionName(), defaultTicks, 1, Integer.MAX_VALUE)
        .unit(SettingUnit.TICKS)
        .jsonKey("pickDurations." + tier.optionName())
        .rule(
            PickDurations::neverFasterWhenHarder,
            HARDER_METAL_PICKS_FASTER,
            PickDurations::slowHarderMetals);
  }

  private static boolean neverFasterWhenHarder(final ConfigValues values) {
    return values.get(GOLD) <= values.get(COPPER)
        && values.get(COPPER) <= values.get(IRON)
        && values.get(IRON) <= values.get(DIAMOND);
  }

  private static ConfigValues slowHarderMetals(final ConfigValues values) {
    final int copper = Math.max(values.get(COPPER), values.get(GOLD));
    final int iron = Math.max(values.get(IRON), copper);
    final int diamond = Math.max(values.get(DIAMOND), iron);
    return values.with(COPPER, copper).with(IRON, iron).with(DIAMOND, diamond);
  }
}
