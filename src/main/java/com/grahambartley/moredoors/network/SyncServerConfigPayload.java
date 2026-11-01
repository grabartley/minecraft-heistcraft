package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.AlarmConfig;
import com.grahambartley.moredoors.config.AutomaticDoorConfig;
import com.grahambartley.moredoors.config.BuiltInLockConfig;
import com.grahambartley.moredoors.config.CamouflageConfig;
import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.FenceConfig;
import com.grahambartley.moredoors.config.GateLeverConfig;
import com.grahambartley.moredoors.config.HatchConfig;
import com.grahambartley.moredoors.config.KnockConfig;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.LocksmithConfig;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.PickDurations;
import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import com.grahambartley.moredoors.config.SwitchConfig;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncServerConfigPayload(MoreDoorsConfig config) implements CustomPayload {

  public static final CustomPayload.Id<SyncServerConfigPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "sync_server_config"));

  private static final PacketCodec<PacketByteBuf, MultiBlockConfig> MULTI_BLOCK =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          MultiBlockConfig::minDoorHeight,
          PacketCodecs.VAR_INT,
          MultiBlockConfig::maxDoorHeight,
          PacketCodecs.VAR_INT,
          MultiBlockConfig::minDoorWidth,
          PacketCodecs.VAR_INT,
          MultiBlockConfig::maxDoorWidth,
          PacketCodecs.BOOL,
          MultiBlockConfig::splitWideDoorsIntoDoubleDoors,
          MultiBlockConfig::new);

  private static final PacketCodec<PacketByteBuf, AutomaticDoorConfig> AUTOMATIC =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          AutomaticDoorConfig::enabled,
          PacketCodecs.VAR_INT,
          AutomaticDoorConfig::detectionDistance,
          AutomaticDoorConfig::new);

  private static final PacketCodec<PacketByteBuf, SlidingDoorConfig> SLIDING_DOORS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          SlidingDoorConfig::slidingDoorsEnabled,
          PacketCodecs.VAR_INT,
          SlidingDoorConfig::slideTicksPerBlock,
          AUTOMATIC,
          SlidingDoorConfig::automatic,
          SlidingDoorConfig::new);

  private static final PacketCodec<PacketByteBuf, PickDurations> PICK_DURATIONS =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          PickDurations::goldTicks,
          PacketCodecs.VAR_INT,
          PickDurations::copperTicks,
          PacketCodecs.VAR_INT,
          PickDurations::ironTicks,
          PacketCodecs.VAR_INT,
          PickDurations::diamondTicks,
          PickDurations::new);

  private static final PacketCodec<PacketByteBuf, PickingConfig> PICKING =
      PacketCodec.tuple(
          PICK_DURATIONS,
          PickingConfig::durations,
          PacketCodecs.BOOL,
          PickingConfig::minigameEnabled,
          PickingConfig::new);

  private static final PacketCodec<PacketByteBuf, LockConfig> LOCKS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          LockConfig::locksEnabled,
          PacketCodecs.BOOL,
          LockConfig::lockpickingEnabled,
          PacketCodecs.VAR_INT,
          LockConfig::keyringCapacity,
          PacketCodecs.BOOL,
          LockConfig::dropLockOnBreak,
          PICKING,
          LockConfig::picking,
          LockConfig::new);

  private static final PacketCodec<PacketByteBuf, KnockConfig> KNOCKS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          KnockConfig::enabled,
          PacketCodecs.VAR_INT,
          KnockConfig::radius,
          PacketCodecs.VAR_INT,
          KnockConfig::volume,
          KnockConfig::new);

  private static final PacketCodec<PacketByteBuf, DoorbellConfig> DOORBELLS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          DoorbellConfig::enabled,
          PacketCodecs.VAR_INT,
          DoorbellConfig::radius,
          PacketCodecs.VAR_INT,
          DoorbellConfig::volume,
          PacketCodecs.VAR_INT,
          DoorbellConfig::cooldownTicks,
          DoorbellConfig::new);

  private static final PacketCodec<PacketByteBuf, KnockingConfig> KNOCKING =
      PacketCodec.tuple(
          KNOCKS,
          KnockingConfig::knocks,
          DOORBELLS,
          KnockingConfig::doorbells,
          KnockingConfig::new);

  private static final PacketCodec<PacketByteBuf, AdvancementConfig> ADVANCEMENTS =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          AdvancementConfig::goalXp,
          PacketCodecs.VAR_INT,
          AdvancementConfig::challengeXp,
          AdvancementConfig::new);

  private static final PacketCodec<PacketByteBuf, LootConfig> LOOT =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          LootConfig::worldLootEnabled,
          PacketCodecs.VAR_INT,
          LootConfig::worldLootWeight,
          PacketCodecs.BOOL,
          LootConfig::lockLootEnabled,
          PacketCodecs.BOOL,
          LootConfig::pickLootEnabled,
          LootConfig::new);

  private static final PacketCodec<PacketByteBuf, CamouflageConfig> CAMOUFLAGE =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          CamouflageConfig::hidesLock,
          PacketCodecs.BOOL,
          CamouflageConfig::pickByHand,
          PacketCodecs.BOOL,
          CamouflageConfig::copiesTinted,
          CamouflageConfig::new);

  private static final PacketCodec<PacketByteBuf, HatchConfig> HATCHES =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          HatchConfig::minHatchSize,
          PacketCodecs.VAR_INT,
          HatchConfig::maxHatchSize,
          PacketCodecs.BOOL,
          HatchConfig::splitWideHatches,
          PacketCodecs.BOOL,
          HatchConfig::trapdoorLocksEnabled,
          HatchConfig::new);

  private static final PacketCodec<PacketByteBuf, BuiltInLockConfig> BUILT_IN_LOCKS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          BuiltInLockConfig::builtInLocksEnabled,
          LockMetal.PACKET_CODEC,
          BuiltInLockConfig::vaultDoorMetal,
          LockMetal.PACKET_CODEC,
          BuiltInLockConfig::netheriteDoorMetal,
          LockMetal.PACKET_CODEC,
          BuiltInLockConfig::vaultHatchMetal,
          PacketCodecs.BOOL,
          BuiltInLockConfig::builtInStartsLocked,
          PacketCodecs.VAR_INT,
          BuiltInLockConfig::vaultDoorSeconds,
          BuiltInLockConfig::new);

  private static final PacketCodec<PacketByteBuf, FenceConfig> FENCE =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          FenceConfig::fenceEnabled,
          PacketCodecs.VAR_INT,
          FenceConfig::hideoutChance,
          PacketCodecs.VAR_INT,
          FenceConfig::fencePriceScale,
          PacketCodecs.BOOL,
          FenceConfig::stolenOnly,
          FenceConfig::new);

  private static final PacketCodec<PacketByteBuf, GateLeverConfig> GATE_LEVERS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          GateLeverConfig::gateLeversEnabled,
          PacketCodecs.VAR_INT,
          GateLeverConfig::gateLeverRange,
          GateLeverConfig::new);

  private static final PacketCodec<PacketByteBuf, SwitchConfig> SWITCHES =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          SwitchConfig::keyholesEnabled,
          PacketCodecs.VAR_INT,
          SwitchConfig::keyholePulseTicks,
          PacketCodecs.BOOL,
          SwitchConfig::keyholeLatchEnabled,
          PacketCodecs.BOOL,
          SwitchConfig::keyholePickingEnabled,
          SwitchConfig::new);

  private static final PacketCodec<PacketByteBuf, AlarmConfig> ALARMS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          AlarmConfig::alarmsEnabled,
          PacketCodecs.VAR_INT,
          AlarmConfig::alarmRadius,
          PacketCodecs.VAR_INT,
          AlarmConfig::alarmVolume,
          PacketCodecs.VAR_INT,
          AlarmConfig::alarmCooldownTicks,
          PacketCodecs.VAR_INT,
          AlarmConfig::alarmDoorbellRadius,
          PacketCodecs.BOOL,
          AlarmConfig::alarmOnGiveUp,
          AlarmConfig::new);

  private static final PacketCodec<PacketByteBuf, LocksmithConfig> LOCKSMITH =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          LocksmithConfig::locksmithEnabled,
          PacketCodecs.BOOL,
          LocksmithConfig::locksmithShopsEnabled,
          PacketCodecs.BOOL,
          LocksmithConfig::keyCopyEnabled,
          PacketCodecs.VAR_INT,
          LocksmithConfig::keyCopyEmeralds,
          LocksmithConfig::new);

  private static final List<ConfigWireSection<?>> SECTIONS =
      List.of(
          new ConfigWireSection<>(
              MULTI_BLOCK, MoreDoorsConfig::multiBlock, MoreDoorsConfig::withMultiBlock),
          new ConfigWireSection<>(
              SLIDING_DOORS, MoreDoorsConfig::slidingDoors, MoreDoorsConfig::withSlidingDoors),
          new ConfigWireSection<>(LOCKS, MoreDoorsConfig::locks, MoreDoorsConfig::withLocks),
          new ConfigWireSection<>(
              KNOCKING, MoreDoorsConfig::knocking, MoreDoorsConfig::withKnocking),
          new ConfigWireSection<>(
              ADVANCEMENTS, MoreDoorsConfig::advancements, MoreDoorsConfig::withAdvancements),
          new ConfigWireSection<>(LOOT, MoreDoorsConfig::loot, MoreDoorsConfig::withLoot),
          new ConfigWireSection<>(
              CAMOUFLAGE, MoreDoorsConfig::camouflage, MoreDoorsConfig::withCamouflage),
          new ConfigWireSection<>(HATCHES, MoreDoorsConfig::hatches, MoreDoorsConfig::withHatches),
          new ConfigWireSection<>(
              BUILT_IN_LOCKS, MoreDoorsConfig::builtInLocks, MoreDoorsConfig::withBuiltInLocks),
          new ConfigWireSection<>(
              GATE_LEVERS, MoreDoorsConfig::gateLevers, MoreDoorsConfig::withGateLevers),
          new ConfigWireSection<>(
              SWITCHES, MoreDoorsConfig::switches, MoreDoorsConfig::withSwitches),
          new ConfigWireSection<>(ALARMS, MoreDoorsConfig::alarms, MoreDoorsConfig::withAlarms),
          new ConfigWireSection<>(
              LOCKSMITH, MoreDoorsConfig::locksmith, MoreDoorsConfig::withLocksmith),
          new ConfigWireSection<>(FENCE, MoreDoorsConfig::fence, MoreDoorsConfig::withFence));

  private static final PacketCodec<PacketByteBuf, MoreDoorsConfig> CONFIG =
      PacketCodec.ofStatic(
          (buf, config) -> SECTIONS.forEach(section -> section.encode(buf, config)),
          buf -> {
            MoreDoorsConfig config = MoreDoorsConfig.DEFAULT;
            for (final ConfigWireSection<?> section : SECTIONS) {
              config = section.decode(buf, config);
            }
            return config;
          });

  public static final PacketCodec<PacketByteBuf, SyncServerConfigPayload> CODEC =
      PacketCodec.tuple(CONFIG, SyncServerConfigPayload::config, SyncServerConfigPayload::new);

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
