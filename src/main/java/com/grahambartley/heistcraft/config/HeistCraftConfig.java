package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSpec;
import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;

public record HeistCraftConfig(
    MultiBlockConfig multiBlock,
    SlidingDoorConfig slidingDoors,
    LockConfig locks,
    KnockingConfig knocking,
    AdvancementConfig advancements,
    LootConfig loot,
    CamouflageConfig camouflage,
    HatchConfig hatches,
    BuiltInLockConfig builtInLocks,
    GateLeverConfig gateLevers,
    SwitchConfig switches,
    AlarmConfig alarms,
    LocksmithConfig locksmith,
    VaultConfig vaults,
    FenceConfig fence,
    HeistConfig heists,
    GunConfig guns,
    WantedConfig wanted,
    GoreConfig gore,
    JobConfig jobs,
    SkillConfig skills) {

  public static final ConfigSpec SPEC =
      ConfigSpec.builder("heistcraft")
          .add(PlayerSettings.SECTION)
          .add(MultiBlockConfig.SECTION)
          .add(SlidingDoorConfig.SECTION)
          .add(LockConfig.SECTION)
          .add(KnockingConfig.SECTION)
          .add(AdvancementConfig.SECTION)
          .add(LootConfig.SECTION)
          .add(CamouflageConfig.SECTION)
          .add(HatchConfig.SECTION)
          .add(BuiltInLockConfig.SECTION)
          .add(GateLeverConfig.SECTION)
          .add(SwitchConfig.SECTION)
          .add(AlarmConfig.SECTION)
          .add(LocksmithConfig.SECTION)
          .add(VaultConfig.SECTION)
          .add(FenceConfig.SECTION)
          .add(HeistConfig.SECTION)
          .add(GunConfig.SECTION)
          .add(WantedConfig.SECTION)
          .add(GoreConfig.SECTION)
          .add(JobConfig.SECTION)
          .add(SkillConfig.SECTION)
          .clientFile("heistcraft/client-state.json")
          .legacyReader(UnversionedSettings::read)
          .build();

  public static final HeistCraftConfig DEFAULT = read(Setting::defaultValue);

  public static HeistCraftConfig from(final ConfigValues values) {
    return read(values::get);
  }

  private static HeistCraftConfig read(final SettingReader settings) {
    return new HeistCraftConfig(
        MultiBlockConfig.from(settings),
        SlidingDoorConfig.from(settings),
        LockConfig.from(settings),
        KnockingConfig.from(settings),
        AdvancementConfig.from(settings),
        LootConfig.from(settings),
        CamouflageConfig.from(settings),
        HatchConfig.from(settings),
        BuiltInLockConfig.from(settings),
        GateLeverConfig.from(settings),
        SwitchConfig.from(settings),
        AlarmConfig.from(settings),
        LocksmithConfig.from(settings),
        VaultConfig.from(settings),
        FenceConfig.from(settings),
        HeistConfig.from(settings),
        GunConfig.from(settings),
        WantedConfig.from(settings),
        GoreConfig.from(settings),
        JobConfig.from(settings),
        SkillConfig.from(settings));
  }
}
