package com.grahambartley.heistcraft.config;

import static com.grahambartley.heistcraft.config.ConfigJson.readBoolean;
import static com.grahambartley.heistcraft.config.ConfigJson.readInt;
import static com.grahambartley.heistcraft.config.ConfigJson.readInts;
import static com.grahambartley.heistcraft.config.ConfigJson.readObject;
import static com.grahambartley.heistcraft.config.ConfigJson.readString;
import static com.grahambartley.heistcraft.config.ConfigJson.writeInts;

import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.lock.LockMetal;

public final class ConfigJsonSections {

  static final String KEY_MULTI_BLOCK = "multiBlock";
  static final String KEY_SLIDING_DOORS = "slidingDoors";
  static final String KEY_LOCKS = "locks";
  static final String KEY_KNOCKING = "knocking";
  static final String KEY_ADVANCEMENTS = "advancements";
  static final String KEY_LOOT = "loot";
  static final String KEY_CAMOUFLAGE = "camouflage";
  static final String KEY_HATCHES = "hatches";
  static final String KEY_CAMOUFLAGE_HIDES_LOCK = "camouflageHidesLock";
  static final String KEY_CAMOUFLAGE_PICK_BY_HAND = "camouflagePickByHand";
  static final String KEY_CAMOUFLAGE_COPIES_TINTED = "camouflageCopiesTinted";
  static final String KEY_BUILT_IN_LOCKS = "builtInLocks";
  static final String KEY_GATE_LEVERS = "gateLevers";
  static final String KEY_FENCE = "fence";
  static final String KEY_FENCE_ENABLED = "fenceEnabled";
  static final String KEY_HIDEOUT_CHANCE = "hideoutChance";
  static final String KEY_FENCE_PRICE_SCALE = "fencePriceScale";
  static final String KEY_STOLEN_ONLY = "stolenOnly";
  static final String KEY_GUNS = "guns";
  static final String KEY_WANTED = "wanted";
  static final String KEY_GORE = "gore";
  static final String KEY_DISMEMBERMENT_ENABLED = "dismembermentEnabled";
  static final String KEY_PLAYERS_CAN_BE_MAIMED = "playersCanBeMaimed";
  static final String KEY_JOBS = "jobs";
  static final String KEY_VILLAGE_CHESTS_OWNED = "villageChestsOwned";
  static final String KEY_GRUDGE_FADE_PER_DAY = "grudgeFadePerDay";
  static final String KEY_SKILLS = "skills";
  static final String KEY_SKILLS_ENABLED = "skillsEnabled";
  static final String KEY_SKILL_XP_SCALE = "skillXpScale";
  static final String KEY_WANTED_ENABLED = "wantedEnabled";
  static final String KEY_BOUNTY_PARTIES_ENABLED = "bountyPartiesEnabled";
  static final String KEY_WANTED_DECAY_DAYS = "wantedDecayDays";
  static final String KEY_BOUNTY_INTERVAL_MINUTES = "bountyIntervalMinutes";
  static final String KEY_GUN_DAMAGE = "gunDamage";
  static final String KEY_EXPLOSIVES_BREAK_BLOCKS = "explosivesBreakBlocks";
  static final String KEY_EXPLOSIVES_BREAK_BLOCKS_IN_WARD = "explosivesBreakBlocksInWard";
  static final String KEY_HEISTS = "heists";
  static final String KEY_CREW_MAX_SIZE = "crewMaxSize";
  static final String KEY_SUSPICION_GAIN = "suspicionGain";
  static final String KEY_NOTICE_SPEED = "noticeSpeed";
  static final String KEY_AWARENESS_INDICATORS = "awarenessIndicators";
  static final String KEY_MARK_SECONDS = "markSeconds";
  static final String KEY_INTERIOR_REROLL_ENABLED = "interiorRerollEnabled";
  static final String KEY_PLAN_BONUS = "planBonus";
  static final String KEY_CREW_SHARE_SCALE = "crewShareScale";
  static final String KEY_DOWNED_ENABLED = "downedEnabled";
  static final String KEY_SWITCHES = "switches";
  static final String KEY_ALARMS = "alarms";
  static final String KEY_LOCKSMITH = "locksmith";
  static final String KEY_VAULTS = "vaults";
  static final String KEY_LOCKSMITH_ENABLED = "locksmithEnabled";
  static final String KEY_LOCKSMITH_SHOPS_ENABLED = "locksmithShopsEnabled";
  static final String KEY_KEY_COPY_ENABLED = "keyCopyEnabled";
  static final String KEY_KEY_COPY_EMERALDS = "keyCopyEmeralds";
  static final String KEY_ALARMS_ENABLED = "alarmsEnabled";
  static final String KEY_ALARM_RADIUS = "alarmRadius";
  static final String KEY_ALARM_VOLUME = "alarmVolume";
  static final String KEY_ALARM_COOLDOWN_TICKS = "alarmCooldownTicks";
  static final String KEY_ALARM_DOORBELL_RADIUS = "alarmDoorbellRadius";
  static final String KEY_ALARM_ON_GIVE_UP = "alarmOnGiveUp";
  static final String KEY_KEYHOLES_ENABLED = "keyholesEnabled";
  static final String KEY_KEYHOLE_PULSE_TICKS = "keyholePulseTicks";
  static final String KEY_KEYHOLE_LATCH_ENABLED = "keyholeLatchEnabled";
  static final String KEY_KEYHOLE_PICKING_ENABLED = "keyholePickingEnabled";
  static final String KEY_GATE_LEVERS_ENABLED = "gateLeversEnabled";
  static final String KEY_GATE_LEVER_RANGE = "gateLeverRange";

  static final String KEY_MIN_DOOR_HEIGHT = "minDoorHeight";
  static final String KEY_MAX_DOOR_HEIGHT = "maxDoorHeight";
  static final String KEY_MIN_DOOR_WIDTH = "minDoorWidth";
  static final String KEY_MAX_DOOR_WIDTH = "maxDoorWidth";
  static final String KEY_SPLIT_WIDE_DOORS = "splitWideDoorsIntoDoubleDoors";
  static final String KEY_SLIDING_DOORS_ENABLED = "slidingDoorsEnabled";
  static final String KEY_AUTOMATIC_OPENING_ENABLED = "automaticOpeningEnabled";
  static final String KEY_AUTOMATIC_DETECTION_DISTANCE = "automaticDetectionDistance";
  static final String KEY_LOCKS_ENABLED = "locksEnabled";
  static final String KEY_LOCKPICKING_ENABLED = "lockpickingEnabled";
  static final String KEY_KEYRING_CAPACITY = "keyringCapacity";
  static final String KEY_DROP_LOCK_ON_BREAK = "dropLockOnBreak";
  static final String KEY_PICK_DURATIONS = "pickDurations";
  static final String KEY_MINIGAME_ENABLED = "minigameEnabled";
  static final String KEY_KNOCKING_ENABLED = "knockingEnabled";
  static final String KEY_KNOCK_RADIUS = "knockRadius";
  static final String KEY_KNOCK_VOLUME = "knockVolume";
  static final String KEY_DOORBELLS_ENABLED = "doorbellsEnabled";
  static final String KEY_DOORBELL_RADIUS = "doorbellRadius";
  static final String KEY_DOORBELL_VOLUME = "doorbellVolume";
  static final String KEY_DOORBELL_COOLDOWN = "doorbellCooldown";
  static final String KEY_ADVANCEMENT_GOAL_XP = "advancementGoalXp";
  static final String KEY_ADVANCEMENT_CHALLENGE_XP = "advancementChallengeXp";
  static final String KEY_WORLD_LOOT_ENABLED = "worldLootEnabled";
  static final String KEY_WORLD_LOOT_WEIGHT = "worldLootWeight";
  static final String KEY_LOCK_LOOT_ENABLED = "lockLootEnabled";
  static final String KEY_PICK_LOOT_ENABLED = "pickLootEnabled";
  static final String KEY_MIN_HATCH_SIZE = "minHatchSize";
  static final String KEY_MAX_HATCH_SIZE = "maxHatchSize";
  static final String KEY_SPLIT_WIDE_HATCHES = "splitWideHatches";
  static final String KEY_TRAPDOOR_LOCKS_ENABLED = "trapdoorLocksEnabled";
  static final String KEY_BUILT_IN_LOCKS_ENABLED = "builtInLocksEnabled";
  static final String KEY_VAULT_DOOR_METAL = "vaultDoorMetal";
  static final String KEY_NETHERITE_DOOR_METAL = "netheriteDoorMetal";
  static final String KEY_VAULT_HATCH_METAL = "vaultHatchMetal";
  static final String KEY_BUILT_IN_STARTS_LOCKED = "builtInStartsLocked";
  static final String KEY_VAULT_DOOR_SECONDS = "vaultDoorSeconds";

  public static final ConfigJsonSection<MultiBlockConfig> MULTI_BLOCK =
      new ConfigJsonSection<>(
          KEY_MULTI_BLOCK,
          HeistCraftConfig::multiBlock,
          HeistCraftConfig::withMultiBlock,
          ConfigJsonSections::multiBlockJson,
          ConfigJsonSections::readMultiBlock);

  public static final ConfigJsonSection<SlidingDoorConfig> SLIDING_DOORS =
      new ConfigJsonSection<>(
          KEY_SLIDING_DOORS,
          HeistCraftConfig::slidingDoors,
          HeistCraftConfig::withSlidingDoors,
          ConfigJsonSections::slidingDoorsJson,
          ConfigJsonSections::readSlidingDoors);

  public static final ConfigJsonSection<LockConfig> LOCKS =
      new ConfigJsonSection<>(
          KEY_LOCKS,
          HeistCraftConfig::locks,
          HeistCraftConfig::withLocks,
          ConfigJsonSections::locksJson,
          ConfigJsonSections::readLocks);

  public static final ConfigJsonSection<VaultConfig> VAULTS =
      new ConfigJsonSection<>(
          KEY_VAULTS,
          HeistCraftConfig::vaults,
          HeistCraftConfig::withVaults,
          VaultConfigJson::write,
          VaultConfigJson::read);

  public static final ConfigJsonSection<KnockingConfig> KNOCKING =
      new ConfigJsonSection<>(
          KEY_KNOCKING,
          HeistCraftConfig::knocking,
          HeistCraftConfig::withKnocking,
          ConfigJsonSections::knockingJson,
          ConfigJsonSections::readKnocking);

  public static final ConfigJsonSection<AdvancementConfig> ADVANCEMENTS =
      new ConfigJsonSection<>(
          KEY_ADVANCEMENTS,
          HeistCraftConfig::advancements,
          HeistCraftConfig::withAdvancements,
          ConfigJsonSections::advancementsJson,
          ConfigJsonSections::readAdvancements);

  public static final ConfigJsonSection<LootConfig> LOOT =
      new ConfigJsonSection<>(
          KEY_LOOT,
          HeistCraftConfig::loot,
          HeistCraftConfig::withLoot,
          ConfigJsonSections::lootJson,
          ConfigJsonSections::readLoot);

  public static final ConfigJsonSection<CamouflageConfig> CAMOUFLAGE =
      new ConfigJsonSection<>(
          KEY_CAMOUFLAGE,
          HeistCraftConfig::camouflage,
          HeistCraftConfig::withCamouflage,
          ConfigJsonSections::camouflageJson,
          ConfigJsonSections::readCamouflage);

  public static final ConfigJsonSection<HatchConfig> HATCHES =
      new ConfigJsonSection<>(
          KEY_HATCHES,
          HeistCraftConfig::hatches,
          HeistCraftConfig::withHatches,
          ConfigJsonSections::hatchesJson,
          ConfigJsonSections::readHatches);

  public static final ConfigJsonSection<BuiltInLockConfig> BUILT_IN_LOCKS =
      new ConfigJsonSection<>(
          KEY_BUILT_IN_LOCKS,
          HeistCraftConfig::builtInLocks,
          HeistCraftConfig::withBuiltInLocks,
          ConfigJsonSections::builtInLocksJson,
          ConfigJsonSections::readBuiltInLocks);

  public static final ConfigJsonSection<FenceConfig> FENCE =
      new ConfigJsonSection<>(
          KEY_FENCE,
          HeistCraftConfig::fence,
          HeistCraftConfig::withFence,
          ConfigJsonSections::fenceJson,
          ConfigJsonSections::readFence);

  public static final ConfigJsonSection<GunConfig> GUNS =
      new ConfigJsonSection<>(
          KEY_GUNS,
          HeistCraftConfig::guns,
          HeistCraftConfig::withGuns,
          ConfigJsonSections::gunsJson,
          ConfigJsonSections::readGuns);

  public static final ConfigJsonSection<WantedConfig> WANTED =
      new ConfigJsonSection<>(
          KEY_WANTED,
          HeistCraftConfig::wanted,
          HeistCraftConfig::withWanted,
          ConfigJsonSections::wantedJson,
          ConfigJsonSections::readWanted);

  public static final ConfigJsonSection<GoreConfig> GORE =
      new ConfigJsonSection<>(
          KEY_GORE,
          HeistCraftConfig::gore,
          HeistCraftConfig::withGore,
          ConfigJsonSections::goreJson,
          ConfigJsonSections::readGore);

  public static final ConfigJsonSection<JobConfig> JOBS =
      new ConfigJsonSection<>(
          KEY_JOBS,
          HeistCraftConfig::jobs,
          HeistCraftConfig::withJobs,
          ConfigJsonSections::jobsJson,
          ConfigJsonSections::readJobs);

  public static final ConfigJsonSection<SkillConfig> SKILLS =
      new ConfigJsonSection<>(
          KEY_SKILLS,
          HeistCraftConfig::skills,
          HeistCraftConfig::withSkills,
          ConfigJsonSections::skillsJson,
          ConfigJsonSections::readSkills);

  public static final ConfigJsonSection<HeistConfig> HEISTS =
      new ConfigJsonSection<>(
          KEY_HEISTS,
          HeistCraftConfig::heists,
          HeistCraftConfig::withHeists,
          ConfigJsonSections::heistsJson,
          ConfigJsonSections::readHeists);

  public static final ConfigJsonSection<GateLeverConfig> GATE_LEVERS =
      new ConfigJsonSection<>(
          KEY_GATE_LEVERS,
          HeistCraftConfig::gateLevers,
          HeistCraftConfig::withGateLevers,
          ConfigJsonSections::gateLeversJson,
          ConfigJsonSections::readGateLevers);

  public static final ConfigJsonSection<SwitchConfig> SWITCHES =
      new ConfigJsonSection<>(
          KEY_SWITCHES,
          HeistCraftConfig::switches,
          HeistCraftConfig::withSwitches,
          ConfigJsonSections::switchesJson,
          ConfigJsonSections::readSwitches);

  public static final ConfigJsonSection<AlarmConfig> ALARMS =
      new ConfigJsonSection<>(
          KEY_ALARMS,
          HeistCraftConfig::alarms,
          HeistCraftConfig::withAlarms,
          ConfigJsonSections::alarmsJson,
          ConfigJsonSections::readAlarms);

  public static final ConfigJsonSection<LocksmithConfig> LOCKSMITH =
      new ConfigJsonSection<>(
          KEY_LOCKSMITH,
          HeistCraftConfig::locksmith,
          HeistCraftConfig::withLocksmith,
          ConfigJsonSections::locksmithJson,
          ConfigJsonSections::readLocksmith);

  private ConfigJsonSections() {}

  private static JsonObject multiBlockJson(final MultiBlockConfig config) {
    final JsonObject multiBlock = new JsonObject();
    multiBlock.addProperty(KEY_MIN_DOOR_HEIGHT, config.minDoorHeight());
    multiBlock.addProperty(KEY_MAX_DOOR_HEIGHT, config.maxDoorHeight());
    multiBlock.addProperty(KEY_MIN_DOOR_WIDTH, config.minDoorWidth());
    multiBlock.addProperty(KEY_MAX_DOOR_WIDTH, config.maxDoorWidth());
    multiBlock.addProperty(KEY_SPLIT_WIDE_DOORS, config.splitWideDoorsIntoDoubleDoors());
    return multiBlock;
  }

  private static JsonObject slidingDoorsJson(final SlidingDoorConfig config) {
    final JsonObject slidingDoors = new JsonObject();
    slidingDoors.addProperty(KEY_SLIDING_DOORS_ENABLED, config.slidingDoorsEnabled());
    slidingDoors.addProperty(KEY_AUTOMATIC_OPENING_ENABLED, config.automatic().enabled());
    slidingDoors.addProperty(
        KEY_AUTOMATIC_DETECTION_DISTANCE, config.automatic().detectionDistance());
    return slidingDoors;
  }

  private static JsonObject locksJson(final LockConfig config) {
    final JsonObject locks = new JsonObject();
    locks.addProperty(KEY_LOCKS_ENABLED, config.locksEnabled());
    locks.addProperty(KEY_LOCKPICKING_ENABLED, config.lockpickingEnabled());
    locks.addProperty(KEY_KEYRING_CAPACITY, config.keyringCapacity());
    locks.addProperty(KEY_DROP_LOCK_ON_BREAK, config.dropLockOnBreak());
    locks.addProperty(KEY_MINIGAME_ENABLED, config.picking().minigameEnabled());
    locks.add(KEY_PICK_DURATIONS, pickDurationsOf(config.picking().durations()));
    return locks;
  }

  private static JsonObject knockingJson(final KnockingConfig config) {
    final JsonObject knocking = new JsonObject();
    final KnockConfig knocks = config.knocks();
    final DoorbellConfig doorbells = config.doorbells();
    knocking.addProperty(KEY_KNOCKING_ENABLED, knocks.enabled());
    knocking.addProperty(KEY_KNOCK_RADIUS, knocks.radius());
    knocking.addProperty(KEY_KNOCK_VOLUME, knocks.volume());
    knocking.addProperty(KEY_DOORBELLS_ENABLED, doorbells.enabled());
    knocking.addProperty(KEY_DOORBELL_RADIUS, doorbells.radius());
    knocking.addProperty(KEY_DOORBELL_VOLUME, doorbells.volume());
    knocking.addProperty(KEY_DOORBELL_COOLDOWN, doorbells.cooldownTicks());
    return knocking;
  }

  private static JsonObject advancementsJson(final AdvancementConfig config) {
    final JsonObject advancements = new JsonObject();
    advancements.addProperty(KEY_ADVANCEMENT_GOAL_XP, config.goalXp());
    advancements.addProperty(KEY_ADVANCEMENT_CHALLENGE_XP, config.challengeXp());
    return advancements;
  }

  private static JsonObject lootJson(final LootConfig config) {
    final JsonObject loot = new JsonObject();
    loot.addProperty(KEY_WORLD_LOOT_ENABLED, config.worldLootEnabled());
    loot.addProperty(KEY_WORLD_LOOT_WEIGHT, config.worldLootWeight());
    loot.addProperty(KEY_LOCK_LOOT_ENABLED, config.lockLootEnabled());
    loot.addProperty(KEY_PICK_LOOT_ENABLED, config.pickLootEnabled());
    return loot;
  }

  private static JsonObject camouflageJson(final CamouflageConfig config) {
    final JsonObject camouflage = new JsonObject();
    camouflage.addProperty(KEY_CAMOUFLAGE_HIDES_LOCK, config.hidesLock());
    camouflage.addProperty(KEY_CAMOUFLAGE_PICK_BY_HAND, config.pickByHand());
    camouflage.addProperty(KEY_CAMOUFLAGE_COPIES_TINTED, config.copiesTinted());
    return camouflage;
  }

  private static JsonObject hatchesJson(final HatchConfig config) {
    final JsonObject hatches = new JsonObject();
    hatches.addProperty(KEY_MIN_HATCH_SIZE, config.minHatchSize());
    hatches.addProperty(KEY_MAX_HATCH_SIZE, config.maxHatchSize());
    hatches.addProperty(KEY_SPLIT_WIDE_HATCHES, config.splitWideHatches());
    hatches.addProperty(KEY_TRAPDOOR_LOCKS_ENABLED, config.trapdoorLocksEnabled());
    return hatches;
  }

  private static JsonObject builtInLocksJson(final BuiltInLockConfig config) {
    final JsonObject builtIn = new JsonObject();
    builtIn.addProperty(KEY_BUILT_IN_LOCKS_ENABLED, config.builtInLocksEnabled());
    builtIn.addProperty(KEY_VAULT_DOOR_METAL, config.vaultDoorMetal().metal());
    builtIn.addProperty(KEY_NETHERITE_DOOR_METAL, config.netheriteDoorMetal().metal());
    builtIn.addProperty(KEY_VAULT_HATCH_METAL, config.vaultHatchMetal().metal());
    builtIn.addProperty(KEY_BUILT_IN_STARTS_LOCKED, config.builtInStartsLocked());
    builtIn.addProperty(KEY_VAULT_DOOR_SECONDS, config.vaultDoorSeconds());
    return builtIn;
  }

  private static MultiBlockConfig readMultiBlock(final JsonObject object) {
    return new MultiBlockConfig(
        readInt(object, KEY_MIN_DOOR_HEIGHT, MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT),
        readInt(object, KEY_MAX_DOOR_HEIGHT, MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT),
        readInt(object, KEY_MIN_DOOR_WIDTH, MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH),
        readInt(object, KEY_MAX_DOOR_WIDTH, MultiBlockConfig.DEFAULT_MAX_DOOR_WIDTH),
        readBoolean(
            object,
            KEY_SPLIT_WIDE_DOORS,
            MultiBlockConfig.DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS));
  }

  private static SlidingDoorConfig readSlidingDoors(final JsonObject object) {
    return new SlidingDoorConfig(
        readBoolean(
            object, KEY_SLIDING_DOORS_ENABLED, SlidingDoorConfig.DEFAULT_SLIDING_DOORS_ENABLED),
        new AutomaticDoorConfig(
            readBoolean(object, KEY_AUTOMATIC_OPENING_ENABLED, AutomaticDoorConfig.DEFAULT_ENABLED),
            readInt(
                object,
                KEY_AUTOMATIC_DETECTION_DISTANCE,
                AutomaticDoorConfig.DEFAULT_DETECTION_DISTANCE)));
  }

  private static LockConfig readLocks(final JsonObject object) {
    return new LockConfig(
        readBoolean(object, KEY_LOCKS_ENABLED, LockConfig.DEFAULT_LOCKS_ENABLED),
        readBoolean(object, KEY_LOCKPICKING_ENABLED, LockConfig.DEFAULT_LOCKPICKING_ENABLED),
        readInt(object, KEY_KEYRING_CAPACITY, LockConfig.DEFAULT_KEYRING_CAPACITY),
        readBoolean(object, KEY_DROP_LOCK_ON_BREAK, LockConfig.DEFAULT_DROP_LOCK_ON_BREAK),
        new PickingConfig(
            readPickDurations(readObject(object, KEY_PICK_DURATIONS)),
            readBoolean(object, KEY_MINIGAME_ENABLED, PickingConfig.DEFAULT_MINIGAME_ENABLED)));
  }

  private static JsonObject pickDurationsOf(final PickDurations durations) {
    final JsonObject object = new JsonObject();
    for (final PickTier tier : PickTier.values()) {
      object.addProperty(tier.optionName(), durations.ticksFor(tier));
    }
    return object;
  }

  private static PickDurations readPickDurations(final JsonObject object) {
    PickDurations durations = PickDurations.DEFAULT;
    for (final PickTier tier : PickTier.values()) {
      durations = tier.setOn(durations, readInt(object, tier.optionName(), tier.defaultTicks()));
    }
    return durations;
  }

  private static KnockingConfig readKnocking(final JsonObject object) {
    return new KnockingConfig(
        new KnockConfig(
            readBoolean(object, KEY_KNOCKING_ENABLED, KnockConfig.DEFAULT_ENABLED),
            readInt(object, KEY_KNOCK_RADIUS, KnockConfig.DEFAULT_RADIUS),
            readInt(object, KEY_KNOCK_VOLUME, KnockConfig.DEFAULT_VOLUME)),
        new DoorbellConfig(
            readBoolean(object, KEY_DOORBELLS_ENABLED, DoorbellConfig.DEFAULT_ENABLED),
            readInt(object, KEY_DOORBELL_RADIUS, DoorbellConfig.DEFAULT_RADIUS),
            readInt(object, KEY_DOORBELL_VOLUME, DoorbellConfig.DEFAULT_VOLUME),
            readInt(object, KEY_DOORBELL_COOLDOWN, DoorbellConfig.DEFAULT_COOLDOWN_TICKS)));
  }

  private static AdvancementConfig readAdvancements(final JsonObject object) {
    return new AdvancementConfig(
        readInt(object, KEY_ADVANCEMENT_GOAL_XP, AdvancementConfig.DEFAULT_GOAL_XP),
        readInt(object, KEY_ADVANCEMENT_CHALLENGE_XP, AdvancementConfig.DEFAULT_CHALLENGE_XP));
  }

  private static CamouflageConfig readCamouflage(final JsonObject object) {
    return new CamouflageConfig(
        readBoolean(object, KEY_CAMOUFLAGE_HIDES_LOCK, CamouflageConfig.DEFAULT_HIDES_LOCK),
        readBoolean(object, KEY_CAMOUFLAGE_PICK_BY_HAND, CamouflageConfig.DEFAULT_PICK_BY_HAND),
        readBoolean(object, KEY_CAMOUFLAGE_COPIES_TINTED, CamouflageConfig.DEFAULT_COPIES_TINTED));
  }

  private static HatchConfig readHatches(final JsonObject object) {
    return new HatchConfig(
        readInt(object, KEY_MIN_HATCH_SIZE, HatchConfig.DEFAULT_MIN_HATCH_SIZE),
        readInt(object, KEY_MAX_HATCH_SIZE, HatchConfig.DEFAULT_MAX_HATCH_SIZE),
        readBoolean(object, KEY_SPLIT_WIDE_HATCHES, HatchConfig.DEFAULT_SPLIT_WIDE_HATCHES),
        readBoolean(
            object, KEY_TRAPDOOR_LOCKS_ENABLED, HatchConfig.DEFAULT_TRAPDOOR_LOCKS_ENABLED));
  }

  private static JsonObject fenceJson(final FenceConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_FENCE_ENABLED, config.fenceEnabled());
    section.addProperty(KEY_HIDEOUT_CHANCE, config.hideoutChance());
    section.addProperty(KEY_FENCE_PRICE_SCALE, config.fencePriceScale());
    section.addProperty(KEY_STOLEN_ONLY, config.stolenOnly());
    return section;
  }

  private static JsonObject gunsJson(final GunConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_GUN_DAMAGE, config.gunDamage());
    section.addProperty(KEY_EXPLOSIVES_BREAK_BLOCKS, config.explosivesBreakBlocks());
    section.addProperty(KEY_EXPLOSIVES_BREAK_BLOCKS_IN_WARD, config.explosivesBreakBlocksInWard());
    return section;
  }

  private static GunConfig readGuns(final JsonObject object) {
    return new GunConfig(
        readInt(object, KEY_GUN_DAMAGE, GunConfig.DEFAULT_GUN_DAMAGE),
        readBoolean(object, KEY_EXPLOSIVES_BREAK_BLOCKS, GunConfig.DEFAULT_EXPLOSIVES_BREAK_BLOCKS),
        readBoolean(
            object,
            KEY_EXPLOSIVES_BREAK_BLOCKS_IN_WARD,
            GunConfig.DEFAULT_EXPLOSIVES_BREAK_BLOCKS_IN_WARD));
  }

  private static JsonObject goreJson(final GoreConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_DISMEMBERMENT_ENABLED, config.dismembermentEnabled());
    section.addProperty(KEY_PLAYERS_CAN_BE_MAIMED, config.playersCanBeMaimed());
    return section;
  }

  private static GoreConfig readGore(final JsonObject object) {
    return new GoreConfig(
        readBoolean(object, KEY_DISMEMBERMENT_ENABLED, GoreConfig.DEFAULT_DISMEMBERMENT_ENABLED),
        readBoolean(object, KEY_PLAYERS_CAN_BE_MAIMED, GoreConfig.DEFAULT_PLAYERS_CAN_BE_MAIMED));
  }

  private static JsonObject skillsJson(final SkillConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_SKILLS_ENABLED, config.skillsEnabled());
    section.addProperty(KEY_SKILL_XP_SCALE, config.skillXpScale());
    return section;
  }

  private static SkillConfig readSkills(final JsonObject object) {
    return new SkillConfig(
        readBoolean(object, KEY_SKILLS_ENABLED, SkillConfig.DEFAULT_SKILLS_ENABLED),
        readInt(object, KEY_SKILL_XP_SCALE, SkillConfig.DEFAULT_SKILL_XP_SCALE));
  }

  private static JsonObject jobsJson(final JobConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_VILLAGE_CHESTS_OWNED, config.villageChestsOwned());
    section.addProperty(KEY_GRUDGE_FADE_PER_DAY, config.grudgeFadePerDay());
    return section;
  }

  private static JobConfig readJobs(final JsonObject object) {
    return new JobConfig(
        readBoolean(object, KEY_VILLAGE_CHESTS_OWNED, JobConfig.DEFAULT_VILLAGE_CHESTS_OWNED),
        readInt(object, KEY_GRUDGE_FADE_PER_DAY, JobConfig.DEFAULT_GRUDGE_FADE_PER_DAY));
  }

  private static JsonObject wantedJson(final WantedConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_WANTED_ENABLED, config.wantedEnabled());
    section.addProperty(KEY_BOUNTY_PARTIES_ENABLED, config.bountyPartiesEnabled());
    section.addProperty(KEY_WANTED_DECAY_DAYS, config.wantedDecayDays());
    section.addProperty(KEY_BOUNTY_INTERVAL_MINUTES, config.bountyIntervalMinutes());
    return section;
  }

  private static WantedConfig readWanted(final JsonObject object) {
    return new WantedConfig(
        readBoolean(object, KEY_WANTED_ENABLED, WantedConfig.DEFAULT_WANTED_ENABLED),
        readBoolean(
            object, KEY_BOUNTY_PARTIES_ENABLED, WantedConfig.DEFAULT_BOUNTY_PARTIES_ENABLED),
        readInt(object, KEY_WANTED_DECAY_DAYS, WantedConfig.DEFAULT_WANTED_DECAY_DAYS),
        readInt(object, KEY_BOUNTY_INTERVAL_MINUTES, WantedConfig.DEFAULT_BOUNTY_INTERVAL_MINUTES));
  }

  private static JsonObject heistsJson(final HeistConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_CREW_MAX_SIZE, config.crewMaxSize());
    section.addProperty(KEY_SUSPICION_GAIN, config.suspicionGain());
    section.addProperty(KEY_NOTICE_SPEED, config.noticeSpeed());
    section.addProperty(KEY_AWARENESS_INDICATORS, config.awarenessIndicators());
    section.addProperty(KEY_MARK_SECONDS, config.markSeconds());
    section.addProperty(KEY_INTERIOR_REROLL_ENABLED, config.interiorRerollEnabled());
    section.addProperty(KEY_PLAN_BONUS, config.planBonus());
    section.add(KEY_CREW_SHARE_SCALE, writeInts(config.crewShares().percents()));
    section.addProperty(KEY_DOWNED_ENABLED, config.downedEnabled());
    return section;
  }

  private static HeistConfig readHeists(final JsonObject object) {
    return new HeistConfig(
        readInt(object, KEY_CREW_MAX_SIZE, HeistConfig.DEFAULT_CREW_MAX_SIZE),
        readInt(object, KEY_SUSPICION_GAIN, HeistConfig.DEFAULT_SUSPICION_GAIN),
        readInt(object, KEY_NOTICE_SPEED, HeistConfig.DEFAULT_NOTICE_SPEED),
        readBoolean(object, KEY_AWARENESS_INDICATORS, HeistConfig.DEFAULT_AWARENESS_INDICATORS),
        readInt(object, KEY_MARK_SECONDS, HeistConfig.DEFAULT_MARK_SECONDS),
        readBoolean(
            object, KEY_INTERIOR_REROLL_ENABLED, HeistConfig.DEFAULT_INTERIOR_REROLL_ENABLED),
        readInt(object, KEY_PLAN_BONUS, HeistConfig.DEFAULT_PLAN_BONUS),
        new CrewShares(readInts(object, KEY_CREW_SHARE_SCALE, CrewShares.DEFAULT.percents())),
        readBoolean(object, KEY_DOWNED_ENABLED, HeistConfig.DEFAULT_DOWNED_ENABLED));
  }

  private static FenceConfig readFence(final JsonObject object) {
    return new FenceConfig(
        readBoolean(object, KEY_FENCE_ENABLED, FenceConfig.DEFAULT_FENCE_ENABLED),
        readInt(object, KEY_HIDEOUT_CHANCE, FenceConfig.DEFAULT_HIDEOUT_CHANCE),
        readInt(object, KEY_FENCE_PRICE_SCALE, FenceConfig.DEFAULT_FENCE_PRICE_SCALE),
        readBoolean(object, KEY_STOLEN_ONLY, FenceConfig.DEFAULT_STOLEN_ONLY));
  }

  private static JsonObject gateLeversJson(final GateLeverConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_GATE_LEVERS_ENABLED, config.gateLeversEnabled());
    section.addProperty(KEY_GATE_LEVER_RANGE, config.gateLeverRange());
    return section;
  }

  private static BuiltInLockConfig readBuiltInLocks(final JsonObject object) {
    return new BuiltInLockConfig(
        readBoolean(
            object, KEY_BUILT_IN_LOCKS_ENABLED, BuiltInLockConfig.DEFAULT_BUILT_IN_LOCKS_ENABLED),
        readMetal(object, KEY_VAULT_DOOR_METAL, BuiltInLockConfig.DEFAULT_VAULT_DOOR_METAL),
        readMetal(object, KEY_NETHERITE_DOOR_METAL, BuiltInLockConfig.DEFAULT_NETHERITE_DOOR_METAL),
        readMetal(object, KEY_VAULT_HATCH_METAL, BuiltInLockConfig.DEFAULT_VAULT_HATCH_METAL),
        readBoolean(
            object, KEY_BUILT_IN_STARTS_LOCKED, BuiltInLockConfig.DEFAULT_BUILT_IN_STARTS_LOCKED),
        readInt(object, KEY_VAULT_DOOR_SECONDS, BuiltInLockConfig.DEFAULT_VAULT_DOOR_SECONDS));
  }

  private static LockMetal readMetal(
      final JsonObject object, final String key, final LockMetal fallback) {
    return LockMetal.byMetal(readString(object, key, fallback.metal())).orElse(fallback);
  }

  private static LootConfig readLoot(final JsonObject object) {
    return new LootConfig(
        readBoolean(object, KEY_WORLD_LOOT_ENABLED, LootConfig.DEFAULT_WORLD_LOOT_ENABLED),
        readInt(object, KEY_WORLD_LOOT_WEIGHT, LootConfig.DEFAULT_WORLD_LOOT_WEIGHT),
        readBoolean(object, KEY_LOCK_LOOT_ENABLED, LootConfig.DEFAULT_LOCK_LOOT_ENABLED),
        readBoolean(object, KEY_PICK_LOOT_ENABLED, LootConfig.DEFAULT_PICK_LOOT_ENABLED));
  }

  private static JsonObject switchesJson(final SwitchConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_KEYHOLES_ENABLED, config.keyholesEnabled());
    section.addProperty(KEY_KEYHOLE_PULSE_TICKS, config.keyholePulseTicks());
    section.addProperty(KEY_KEYHOLE_LATCH_ENABLED, config.keyholeLatchEnabled());
    section.addProperty(KEY_KEYHOLE_PICKING_ENABLED, config.keyholePickingEnabled());
    return section;
  }

  private static GateLeverConfig readGateLevers(final JsonObject object) {
    return new GateLeverConfig(
        readBoolean(object, KEY_GATE_LEVERS_ENABLED, GateLeverConfig.DEFAULT_GATE_LEVERS_ENABLED),
        readInt(object, KEY_GATE_LEVER_RANGE, GateLeverConfig.DEFAULT_GATE_LEVER_RANGE));
  }

  private static JsonObject alarmsJson(final AlarmConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_ALARMS_ENABLED, config.alarmsEnabled());
    section.addProperty(KEY_ALARM_RADIUS, config.alarmRadius());
    section.addProperty(KEY_ALARM_VOLUME, config.alarmVolume());
    section.addProperty(KEY_ALARM_COOLDOWN_TICKS, config.alarmCooldownTicks());
    section.addProperty(KEY_ALARM_DOORBELL_RADIUS, config.alarmDoorbellRadius());
    section.addProperty(KEY_ALARM_ON_GIVE_UP, config.alarmOnGiveUp());
    return section;
  }

  private static SwitchConfig readSwitches(final JsonObject object) {
    return new SwitchConfig(
        readBoolean(object, KEY_KEYHOLES_ENABLED, SwitchConfig.DEFAULT_KEYHOLES_ENABLED),
        readInt(object, KEY_KEYHOLE_PULSE_TICKS, SwitchConfig.DEFAULT_KEYHOLE_PULSE_TICKS),
        readBoolean(object, KEY_KEYHOLE_LATCH_ENABLED, SwitchConfig.DEFAULT_KEYHOLE_LATCH_ENABLED),
        readBoolean(
            object, KEY_KEYHOLE_PICKING_ENABLED, SwitchConfig.DEFAULT_KEYHOLE_PICKING_ENABLED));
  }

  private static AlarmConfig readAlarms(final JsonObject object) {
    return new AlarmConfig(
        readBoolean(object, KEY_ALARMS_ENABLED, AlarmConfig.DEFAULT_ALARMS_ENABLED),
        readInt(object, KEY_ALARM_RADIUS, AlarmConfig.DEFAULT_ALARM_RADIUS),
        readInt(object, KEY_ALARM_VOLUME, AlarmConfig.DEFAULT_ALARM_VOLUME),
        readInt(object, KEY_ALARM_COOLDOWN_TICKS, AlarmConfig.DEFAULT_ALARM_COOLDOWN_TICKS),
        readInt(object, KEY_ALARM_DOORBELL_RADIUS, AlarmConfig.DEFAULT_ALARM_DOORBELL_RADIUS),
        readBoolean(object, KEY_ALARM_ON_GIVE_UP, AlarmConfig.DEFAULT_ALARM_ON_GIVE_UP));
  }

  private static JsonObject locksmithJson(final LocksmithConfig config) {
    final JsonObject section = new JsonObject();
    section.addProperty(KEY_LOCKSMITH_ENABLED, config.locksmithEnabled());
    section.addProperty(KEY_LOCKSMITH_SHOPS_ENABLED, config.locksmithShopsEnabled());
    section.addProperty(KEY_KEY_COPY_ENABLED, config.keyCopyEnabled());
    section.addProperty(KEY_KEY_COPY_EMERALDS, config.keyCopyEmeralds());
    return section;
  }

  private static LocksmithConfig readLocksmith(final JsonObject object) {
    return new LocksmithConfig(
        readBoolean(object, KEY_LOCKSMITH_ENABLED, LocksmithConfig.DEFAULT_LOCKSMITH_ENABLED),
        readBoolean(
            object, KEY_LOCKSMITH_SHOPS_ENABLED, LocksmithConfig.DEFAULT_LOCKSMITH_SHOPS_ENABLED),
        readBoolean(object, KEY_KEY_COPY_ENABLED, LocksmithConfig.DEFAULT_KEY_COPY_ENABLED),
        readInt(object, KEY_KEY_COPY_EMERALDS, LocksmithConfig.DEFAULT_KEY_COPY_EMERALDS));
  }
}
