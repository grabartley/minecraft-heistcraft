package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;
import java.util.Optional;

public final class ServerConfigOptions {

  private static final List<ConfigSection<MoreDoorsConfig>> SECTIONS =
      List.of(
          SizeOptions.section(),
          SlidingOptions.section(),
          LockOptions.section(),
          KnockingOptions.section(),
          AdvancementOptions.section(),
          LootOptions.section(),
          CamouflageOptions.section(),
          HatchOptions.section(),
          BuiltInLockOptions.section(),
          GateLeverOptions.section(),
          SwitchOptions.section(),
          AlarmOptions.section(),
          LocksmithOptions.section(),
          VaultOptions.section(),
          FenceOptions.section());
  private static final List<ConfigOption<MoreDoorsConfig>> ALL =
      SECTIONS.stream().flatMap(section -> section.options().stream()).toList();

  private ServerConfigOptions() {}

  public static List<ConfigSection<MoreDoorsConfig>> sections() {
    return SECTIONS;
  }

  public static List<ConfigOption<MoreDoorsConfig>> all() {
    return ALL;
  }

  public static ConfigSection<MoreDoorsConfig> sectionOf(
      final ConfigOption<MoreDoorsConfig> option) {
    return SECTIONS.stream()
        .filter(section -> section.options().contains(option))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException(option.id() + " is in no section"));
  }

  public static Optional<ConfigOption<MoreDoorsConfig>> named(final String id) {
    return ALL.stream().filter(option -> option.id().equals(id)).findFirst();
  }
}
