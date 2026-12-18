package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class GunOptions {

  public static final String SECTION = "guns";
  public static final String GUN_DAMAGE = OptionIds.of(SECTION, "gunDamage");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new IntOption<>(
              GUN_DAMAGE,
              GunConfig.LOWEST_GUN_DAMAGE,
              GunConfig.HIGHEST_GUN_DAMAGE,
              config -> config.guns().gunDamage(),
              (config, value) ->
                  ConfigChange.accepted(config.withGuns(config.guns().withGunDamage(value)))));

  private static final ConfigSection<HeistCraftConfig> GUNS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private GunOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return GUNS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
