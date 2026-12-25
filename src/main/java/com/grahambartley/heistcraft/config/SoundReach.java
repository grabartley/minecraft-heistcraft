package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public final class SoundReach {

  private static final int LARGEST_RADIUS = 64;
  private static final int LOUDEST_VOLUME = 100;

  private SoundReach() {}

  static Setting<Integer> radius(final String key, final int defaultBlocks) {
    return Setting.integer(key, defaultBlocks, 1, LARGEST_RADIUS).unit(SettingUnit.BLOCKS);
  }

  static Setting<Integer> volume(final String key, final int defaultPercent) {
    return Setting.integer(key, defaultPercent, 1, LOUDEST_VOLUME).unit(SettingUnit.PERCENT);
  }

  public static float gainOf(final int volume) {
    return volume / (float) LOUDEST_VOLUME;
  }
}
