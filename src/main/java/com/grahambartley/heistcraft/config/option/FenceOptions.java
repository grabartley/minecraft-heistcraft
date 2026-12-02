package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class FenceOptions {

  public static final String SECTION = "fence";
  public static final String FENCE_ENABLED = OptionIds.of(SECTION, "fenceEnabled");
  public static final String HIDEOUT_CHANCE = OptionIds.of(SECTION, "hideoutChance");
  public static final String FENCE_PRICE_SCALE = OptionIds.of(SECTION, "fencePriceScale");
  public static final String STOLEN_ONLY = OptionIds.of(SECTION, "stolenOnly");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              FENCE_ENABLED,
              config -> config.fence().fenceEnabled(),
              (config, value) -> config.withFence(config.fence().withFenceEnabled(value))),
          new IntOption<>(
              HIDEOUT_CHANCE,
              FenceConfig.LOWEST_HIDEOUT_CHANCE,
              FenceConfig.HIGHEST_HIDEOUT_CHANCE,
              config -> config.fence().hideoutChance(),
              (config, value) ->
                  ConfigChange.accepted(config.withFence(config.fence().withHideoutChance(value)))),
          new IntOption<>(
              FENCE_PRICE_SCALE,
              FenceConfig.LOWEST_FENCE_PRICE_SCALE,
              FenceConfig.HIGHEST_FENCE_PRICE_SCALE,
              config -> config.fence().fencePriceScale(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withFence(config.fence().withFencePriceScale(value)))),
          new BooleanOption<>(
              STOLEN_ONLY,
              config -> config.fence().stolenOnly(),
              (config, value) -> config.withFence(config.fence().withStolenOnly(value))));

  private static final ConfigSection<HeistCraftConfig> FENCE_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private FenceOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return FENCE_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
