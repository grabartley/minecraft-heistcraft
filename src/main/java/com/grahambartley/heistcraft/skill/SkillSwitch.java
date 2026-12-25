package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.config.WorldConfig;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;

public final class SkillSwitch {

  private static volatile Supplier<SkillConfig> clientSettings = () -> SkillConfig.DEFAULT;

  private SkillSwitch() {}

  public static void useClientSettings(final Supplier<SkillConfig> settings) {
    clientSettings = settings;
  }

  public static boolean on(final PlayerEntity player) {
    return (player.getWorld().isClient() ? clientSettings.get() : server()).skillsEnabled();
  }

  static SkillConfig server() {
    return WorldConfig.current().skills();
  }
}
