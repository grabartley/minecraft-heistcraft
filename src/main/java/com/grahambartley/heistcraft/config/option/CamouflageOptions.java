package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class CamouflageOptions {

  public static final String SECTION = "camouflage";
  public static final String HIDES_LOCK = OptionIds.of(SECTION, "camouflageHidesLock");
  public static final String PICK_BY_HAND = OptionIds.of(SECTION, "camouflagePickByHand");
  public static final String COPIES_TINTED = OptionIds.of(SECTION, "camouflageCopiesTinted");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              HIDES_LOCK,
              config -> config.camouflage().hidesLock(),
              (config, value) -> config.withCamouflage(config.camouflage().withHidesLock(value))),
          new BooleanOption<>(
              PICK_BY_HAND,
              config -> config.camouflage().pickByHand(),
              (config, value) -> config.withCamouflage(config.camouflage().withPickByHand(value))),
          new BooleanOption<>(
              COPIES_TINTED,
              config -> config.camouflage().copiesTinted(),
              (config, value) ->
                  config.withCamouflage(config.camouflage().withCopiesTinted(value))));

  private static final ConfigSection<HeistCraftConfig> CAMOUFLAGE_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private CamouflageOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return CAMOUFLAGE_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
