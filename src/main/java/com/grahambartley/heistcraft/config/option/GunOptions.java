package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class GunOptions {

  public static final String SECTION = "guns";
  public static final String GUN_DAMAGE = OptionIds.of(SECTION, "gunDamage");
  public static final String EXPLOSIVES_BREAK_BLOCKS =
      OptionIds.of(SECTION, "explosivesBreakBlocks");
  public static final String EXPLOSIVES_BREAK_BLOCKS_IN_WARD =
      OptionIds.of(SECTION, "explosivesBreakBlocksInWard");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new IntOption<>(
              GUN_DAMAGE,
              GunConfig.LOWEST_GUN_DAMAGE,
              GunConfig.HIGHEST_GUN_DAMAGE,
              config -> config.guns().gunDamage(),
              (config, value) ->
                  ConfigChange.accepted(config.withGuns(config.guns().withGunDamage(value)))),
          new BooleanOption<>(
              EXPLOSIVES_BREAK_BLOCKS,
              config -> config.guns().explosivesBreakBlocks(),
              (config, value) -> config.withGuns(config.guns().withExplosivesBreakBlocks(value))),
          new BooleanOption<>(
              EXPLOSIVES_BREAK_BLOCKS_IN_WARD,
              config -> config.guns().explosivesBreakBlocksInWard(),
              (config, value) ->
                  config.withGuns(config.guns().withExplosivesBreakBlocksInWard(value))));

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
