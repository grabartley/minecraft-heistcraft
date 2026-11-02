package com.grahambartley.moredoors.config;

import java.util.function.Consumer;

public record MoreDoorsConfig(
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
    FenceConfig fence) {

  public static final MoreDoorsConfig DEFAULT = new Edit().finished();

  public MoreDoorsConfig withMultiBlock(final MultiBlockConfig updated) {
    return edited(edit -> edit.multiBlock = updated);
  }

  public MoreDoorsConfig withFence(final FenceConfig updated) {
    return edited(edit -> edit.fence = updated);
  }

  public MoreDoorsConfig withSlidingDoors(final SlidingDoorConfig updated) {
    return edited(edit -> edit.slidingDoors = updated);
  }

  public MoreDoorsConfig withLocks(final LockConfig updated) {
    return edited(edit -> edit.locks = updated);
  }

  public MoreDoorsConfig withKnocking(final KnockingConfig updated) {
    return edited(edit -> edit.knocking = updated);
  }

  public MoreDoorsConfig withAdvancements(final AdvancementConfig updated) {
    return edited(edit -> edit.advancements = updated);
  }

  public MoreDoorsConfig withLoot(final LootConfig updated) {
    return edited(edit -> edit.loot = updated);
  }

  public MoreDoorsConfig withCamouflage(final CamouflageConfig updated) {
    return edited(edit -> edit.camouflage = updated);
  }

  public MoreDoorsConfig withHatches(final HatchConfig updated) {
    return edited(edit -> edit.hatches = updated);
  }

  public MoreDoorsConfig withBuiltInLocks(final BuiltInLockConfig updated) {
    return edited(edit -> edit.builtInLocks = updated);
  }

  public MoreDoorsConfig withGateLevers(final GateLeverConfig updated) {
    return edited(edit -> edit.gateLevers = updated);
  }

  public MoreDoorsConfig withSwitches(final SwitchConfig updated) {
    return edited(edit -> edit.switches = updated);
  }

  public MoreDoorsConfig withAlarms(final AlarmConfig updated) {
    return edited(edit -> edit.alarms = updated);
  }

  public MoreDoorsConfig withLocksmith(final LocksmithConfig updated) {
    return edited(edit -> edit.locksmith = updated);
  }

  public MoreDoorsConfig withVaults(final VaultConfig updated) {
    return edited(edit -> edit.vaults = updated);
  }

  private MoreDoorsConfig edited(final Consumer<Edit> change) {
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

    private Edit() {}

    private Edit(final MoreDoorsConfig config) {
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
    }

    private MoreDoorsConfig finished() {
      return new MoreDoorsConfig(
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
          fence);
    }
  }
}
