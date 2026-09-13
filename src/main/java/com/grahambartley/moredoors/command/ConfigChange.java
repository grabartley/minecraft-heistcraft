package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import net.minecraft.text.Text;

public sealed interface ConfigChange {

  static ConfigChange accepted(final MoreDoorsConfig config) {
    return new Accepted(config);
  }

  static ConfigChange rejected(final Text reason) {
    return new Rejected(reason);
  }

  record Accepted(MoreDoorsConfig config) implements ConfigChange {}

  record Rejected(Text reason) implements ConfigChange {}
}
