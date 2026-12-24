package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import java.util.Optional;

public final class ServerConfigOptions {

  private static final List<ConfigSection<HeistCraftConfig>> SECTIONS =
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
          FenceOptions.section(),
          HeistOptions.section(),
          GunOptions.section(),
          WantedOptions.section(),
          GoreOptions.section(),
          JobOptions.section(),
          SkillOptions.section());
  private static final List<ConfigOption<HeistCraftConfig>> ALL =
      SECTIONS.stream().flatMap(section -> section.options().stream()).toList();

  private ServerConfigOptions() {}

  public static List<ConfigSection<HeistCraftConfig>> sections() {
    return SECTIONS;
  }

  public static List<ConfigOption<HeistCraftConfig>> all() {
    return ALL;
  }

  public static ConfigSection<HeistCraftConfig> sectionOf(
      final ConfigOption<HeistCraftConfig> option) {
    return SECTIONS.stream()
        .filter(section -> section.options().contains(option))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException(option.id() + " is in no section"));
  }

  public static Optional<ConfigOption<HeistCraftConfig>> named(final String id) {
    return ALL.stream().filter(option -> option.id().equals(id)).findFirst();
  }
}
