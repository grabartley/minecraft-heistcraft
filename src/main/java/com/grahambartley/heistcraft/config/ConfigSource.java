package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigValues;
import java.util.function.Supplier;

public final class ConfigSource {

  private final Supplier<ConfigValues> values;

  private volatile Reading last;

  public ConfigSource(final Supplier<ConfigValues> values) {
    this.values = values;
  }

  public HeistCraftConfig current() {
    final ConfigValues now = values.get();
    final Reading known = last;
    if (known != null && known.values() == now) {
      return known.config();
    }
    final HeistCraftConfig config = HeistCraftConfig.from(now);
    last = new Reading(now, config);
    return config;
  }

  private record Reading(ConfigValues values, HeistCraftConfig config) {}
}
