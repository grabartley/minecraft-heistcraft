package com.grahambartley.heistcraft.config;

import java.util.function.Consumer;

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

  public static final HeistCraftConfig DEFAULT = new Edit().finished();

  public HeistCraftConfig withMultiBlock(final MultiBlockConfig updated) {
    return edited(edit -> edit.multiBlock = updated);
  }

  public HeistCraftConfig withFence(final FenceConfig updated) {
    return edited(edit -> edit.fence = updated);
  }

  public HeistCraftConfig withHeists(final HeistConfig updated) {
    return edited(edit -> edit.heists = updated);
  }

  public HeistCraftConfig withGuns(final GunConfig updated) {
    return edited(edit -> edit.guns = updated);
  }

  public HeistCraftConfig withWanted(final WantedConfig updated) {
    return edited(edit -> edit.wanted = updated);
  }

  public HeistCraftConfig withGore(final GoreConfig updated) {
    return edited(edit -> edit.gore = updated);
  }

  public HeistCraftConfig withJobs(final JobConfig updated) {
    return edited(edit -> edit.jobs = updated);
  }

  public HeistCraftConfig withSkills(final SkillConfig updated) {
    return edited(edit -> edit.skills = updated);
  }

  public HeistCraftConfig withSlidingDoors(final SlidingDoorConfig updated) {
    return edited(edit -> edit.slidingDoors = updated);
  }

  public HeistCraftConfig withLocks(final LockConfig updated) {
    return edited(edit -> edit.locks = updated);
  }

  public HeistCraftConfig withKnocking(final KnockingConfig updated) {
    return edited(edit -> edit.knocking = updated);
  }

  public HeistCraftConfig withAdvancements(final AdvancementConfig updated) {
    return edited(edit -> edit.advancements = updated);
  }

  public HeistCraftConfig withLoot(final LootConfig updated) {
    return edited(edit -> edit.loot = updated);
  }

  public HeistCraftConfig withCamouflage(final CamouflageConfig updated) {
    return edited(edit -> edit.camouflage = updated);
  }

  public HeistCraftConfig withHatches(final HatchConfig updated) {
    return edited(edit -> edit.hatches = updated);
  }

  public HeistCraftConfig withBuiltInLocks(final BuiltInLockConfig updated) {
    return edited(edit -> edit.builtInLocks = updated);
  }

  public HeistCraftConfig withGateLevers(final GateLeverConfig updated) {
    return edited(edit -> edit.gateLevers = updated);
  }

  public HeistCraftConfig withSwitches(final SwitchConfig updated) {
    return edited(edit -> edit.switches = updated);
  }

  public HeistCraftConfig withAlarms(final AlarmConfig updated) {
    return edited(edit -> edit.alarms = updated);
  }

  public HeistCraftConfig withLocksmith(final LocksmithConfig updated) {
    return edited(edit -> edit.locksmith = updated);
  }

  public HeistCraftConfig withVaults(final VaultConfig updated) {
    return edited(edit -> edit.vaults = updated);
  }

  private HeistCraftConfig edited(final Consumer<Edit> change) {
    final Edit edit = new Edit(this);
    change.accept(edit);
    return edit.finished();
  }

  private static final class Edit {

    private MultiBlockConfig multiBlock = MultiBlockConfig.DEFAULT;
    private SlidingDoorConfig slidingDoors = SlidingDoorConfig.DEFAULT;
    private LockConfig locks = LockConfig.DEFAULT;
    private KnockingConfig knocking = KnockingConfig.DEFAULT;
    private AdvancementConfig advancements = AdvancementConfig.DEFAULT;
    private LootConfig loot = LootConfig.DEFAULT;
    private CamouflageConfig camouflage = CamouflageConfig.DEFAULT;
    private HatchConfig hatches = HatchConfig.DEFAULT;
    private BuiltInLockConfig builtInLocks = BuiltInLockConfig.DEFAULT;
    private GateLeverConfig gateLevers = GateLeverConfig.DEFAULT;
    private SwitchConfig switches = SwitchConfig.DEFAULT;
    private AlarmConfig alarms = AlarmConfig.DEFAULT;
    private LocksmithConfig locksmith = LocksmithConfig.DEFAULT;
    private VaultConfig vaults = VaultConfig.DEFAULT;
    private FenceConfig fence = FenceConfig.DEFAULT;
    private HeistConfig heists = HeistConfig.DEFAULT;
    private GunConfig guns = GunConfig.DEFAULT;
    private WantedConfig wanted = WantedConfig.DEFAULT;
    private GoreConfig gore = GoreConfig.DEFAULT;
    private JobConfig jobs = JobConfig.DEFAULT;
    private SkillConfig skills = SkillConfig.DEFAULT;

    private Edit() {}

    private Edit(final HeistCraftConfig config) {
      multiBlock = config.multiBlock;
      slidingDoors = config.slidingDoors;
      locks = config.locks;
      knocking = config.knocking;
      advancements = config.advancements;
      loot = config.loot;
      camouflage = config.camouflage;
      hatches = config.hatches;
      builtInLocks = config.builtInLocks;
      gateLevers = config.gateLevers;
      switches = config.switches;
      alarms = config.alarms;
      locksmith = config.locksmith;
      vaults = config.vaults;
      fence = config.fence;
      heists = config.heists;
      guns = config.guns;
      wanted = config.wanted;
      gore = config.gore;
      jobs = config.jobs;
      skills = config.skills;
    }

    private HeistCraftConfig finished() {
      return new HeistCraftConfig(
          multiBlock,
          slidingDoors,
          locks,
          knocking,
          advancements,
          loot,
          camouflage,
          hatches,
          builtInLocks,
          gateLevers,
          switches,
          alarms,
          locksmith,
          vaults,
          fence,
          heists,
          guns,
          wanted,
          gore,
          jobs,
          skills);
    }
  }
}
