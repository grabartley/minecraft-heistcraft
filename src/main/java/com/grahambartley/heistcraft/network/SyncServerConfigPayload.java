package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.AdvancementConfig;
import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.config.AutomaticDoorConfig;
import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.CamouflageConfig;
import com.grahambartley.heistcraft.config.CrewShares;
import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.GateLeverConfig;
import com.grahambartley.heistcraft.config.GoreConfig;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.JobConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.config.LootConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickingConfig;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import com.grahambartley.heistcraft.config.SwitchConfig;
import com.grahambartley.heistcraft.config.WantedConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncServerConfigPayload(HeistCraftConfig config) implements CustomPayload {

  public static final CustomPayload.Id<SyncServerConfigPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "sync_server_config"));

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

  private static final PacketCodec<PacketByteBuf, HeistConfig> HEISTS =
      PacketCodec.ofStatic(
          (buf, heists) -> {
            buf.writeVarInt(heists.crewMaxSize());
            buf.writeVarInt(heists.suspicionGain());
            buf.writeVarInt(heists.noticeSpeed());
            buf.writeBoolean(heists.awarenessIndicators());
            buf.writeVarInt(heists.markSeconds());
            buf.writeBoolean(heists.interiorRerollEnabled());
            buf.writeVarInt(heists.planBonus());
            heists.crewShares().percents().forEach(buf::writeVarInt);
            buf.writeBoolean(heists.downedEnabled());
          },
          buf ->
              new HeistConfig(
                  buf.readVarInt(),
                  buf.readVarInt(),
                  buf.readVarInt(),
                  buf.readBoolean(),
                  buf.readVarInt(),
                  buf.readBoolean(),
                  buf.readVarInt(),
                  new CrewShares(
                      CrewShares.listedSizes().stream().map(size -> buf.readVarInt()).toList()),
                  buf.readBoolean()));

  private static final PacketCodec<PacketByteBuf, GunConfig> GUNS =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          GunConfig::gunDamage,
          PacketCodecs.BOOL,
          GunConfig::explosivesBreakBlocks,
          PacketCodecs.BOOL,
          GunConfig::explosivesBreakBlocksInWard,
          GunConfig::new);

  private static final PacketCodec<PacketByteBuf, WantedConfig> WANTED =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          WantedConfig::wantedEnabled,
          PacketCodecs.BOOL,
          WantedConfig::bountyPartiesEnabled,
          PacketCodecs.VAR_INT,
          WantedConfig::wantedDecayDays,
          PacketCodecs.VAR_INT,
          WantedConfig::bountyIntervalMinutes,
          WantedConfig::new);

  private static final PacketCodec<PacketByteBuf, GoreConfig> GORE =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          GoreConfig::dismembermentEnabled,
          PacketCodecs.BOOL,
          GoreConfig::playersCanBeMaimed,
          GoreConfig::new);

  private static final PacketCodec<PacketByteBuf, JobConfig> JOBS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          JobConfig::villageChestsOwned,
          PacketCodecs.VAR_INT,
          JobConfig::grudgeFadePerDay,
          JobConfig::new);

  private static final PacketCodec<PacketByteBuf, SkillConfig> SKILLS =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          SkillConfig::skillsEnabled,
          PacketCodecs.VAR_INT,
          SkillConfig::skillXpScale,
          SkillConfig::new);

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
              MULTI_BLOCK, HeistCraftConfig::multiBlock, HeistCraftConfig::withMultiBlock),
          new ConfigWireSection<>(
              SLIDING_DOORS, HeistCraftConfig::slidingDoors, HeistCraftConfig::withSlidingDoors),
          new ConfigWireSection<>(LOCKS, HeistCraftConfig::locks, HeistCraftConfig::withLocks),
          new ConfigWireSection<>(
              KNOCKING, HeistCraftConfig::knocking, HeistCraftConfig::withKnocking),
          new ConfigWireSection<>(
              ADVANCEMENTS, HeistCraftConfig::advancements, HeistCraftConfig::withAdvancements),
          new ConfigWireSection<>(LOOT, HeistCraftConfig::loot, HeistCraftConfig::withLoot),
          new ConfigWireSection<>(
              CAMOUFLAGE, HeistCraftConfig::camouflage, HeistCraftConfig::withCamouflage),
          new ConfigWireSection<>(
              HATCHES, HeistCraftConfig::hatches, HeistCraftConfig::withHatches),
          new ConfigWireSection<>(
              BUILT_IN_LOCKS, HeistCraftConfig::builtInLocks, HeistCraftConfig::withBuiltInLocks),
          new ConfigWireSection<>(
              GATE_LEVERS, HeistCraftConfig::gateLevers, HeistCraftConfig::withGateLevers),
          new ConfigWireSection<>(
              SWITCHES, HeistCraftConfig::switches, HeistCraftConfig::withSwitches),
          new ConfigWireSection<>(ALARMS, HeistCraftConfig::alarms, HeistCraftConfig::withAlarms),
          new ConfigWireSection<>(
              LOCKSMITH, HeistCraftConfig::locksmith, HeistCraftConfig::withLocksmith),
          new ConfigWireSection<>(FENCE, HeistCraftConfig::fence, HeistCraftConfig::withFence),
          new ConfigWireSection<>(HEISTS, HeistCraftConfig::heists, HeistCraftConfig::withHeists),
          new ConfigWireSection<>(GUNS, HeistCraftConfig::guns, HeistCraftConfig::withGuns),
          new ConfigWireSection<>(WANTED, HeistCraftConfig::wanted, HeistCraftConfig::withWanted),
          new ConfigWireSection<>(GORE, HeistCraftConfig::gore, HeistCraftConfig::withGore),
          new ConfigWireSection<>(JOBS, HeistCraftConfig::jobs, HeistCraftConfig::withJobs),
          new ConfigWireSection<>(SKILLS, HeistCraftConfig::skills, HeistCraftConfig::withSkills));

  private static final PacketCodec<PacketByteBuf, HeistCraftConfig> CONFIG =
      PacketCodec.ofStatic(
          (buf, config) -> SECTIONS.forEach(section -> section.encode(buf, config)),
          buf -> {
            HeistCraftConfig config = HeistCraftConfig.DEFAULT;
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
