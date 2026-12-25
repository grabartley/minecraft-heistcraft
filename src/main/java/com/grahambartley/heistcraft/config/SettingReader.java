package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.Setting;

@FunctionalInterface
interface SettingReader {

  <T> T get(Setting<T> setting);
}
