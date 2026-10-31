package com.grahambartley.moredoors.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Optional;
import java.util.function.Function;

public final class ConfigSerializer {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  static final String KEY_MULTI_BLOCK = "multiBlock";
  static final String KEY_SLIDING_DOORS = "slidingDoors";
  static final String KEY_LOCKS = "locks";
  static final String KEY_KNOCKING = "knocking";
  static final String KEY_ADVANCEMENTS = "advancements";
  static final String KEY_LOOT = "loot";

  static final String KEY_MIN_DOOR_HEIGHT = "minDoorHeight";
  static final String KEY_MAX_DOOR_HEIGHT = "maxDoorHeight";
  static final String KEY_MIN_DOOR_WIDTH = "minDoorWidth";
  static final String KEY_MAX_DOOR_WIDTH = "maxDoorWidth";
  static final String KEY_SPLIT_WIDE_DOORS = "splitWideDoorsIntoDoubleDoors";
  static final String KEY_SLIDING_DOORS_ENABLED = "slidingDoorsEnabled";
  static final String KEY_SLIDE_TICKS_PER_BLOCK = "slideTicksPerBlock";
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

  private ConfigSerializer() {}

  public static String toJson(final MoreDoorsConfig config) {
    final JsonObject multiBlock = new JsonObject();
    multiBlock.addProperty(KEY_MIN_DOOR_HEIGHT, config.multiBlock().minDoorHeight());
    multiBlock.addProperty(KEY_MAX_DOOR_HEIGHT, config.multiBlock().maxDoorHeight());
    multiBlock.addProperty(KEY_MIN_DOOR_WIDTH, config.multiBlock().minDoorWidth());
    multiBlock.addProperty(KEY_MAX_DOOR_WIDTH, config.multiBlock().maxDoorWidth());
    multiBlock.addProperty(
        KEY_SPLIT_WIDE_DOORS, config.multiBlock().splitWideDoorsIntoDoubleDoors());

    final JsonObject slidingDoors = new JsonObject();
    slidingDoors.addProperty(
        KEY_SLIDING_DOORS_ENABLED, config.slidingDoors().slidingDoorsEnabled());
    slidingDoors.addProperty(KEY_SLIDE_TICKS_PER_BLOCK, config.slidingDoors().slideTicksPerBlock());
    slidingDoors.addProperty(
        KEY_AUTOMATIC_OPENING_ENABLED, config.slidingDoors().automatic().enabled());
    slidingDoors.addProperty(
        KEY_AUTOMATIC_DETECTION_DISTANCE, config.slidingDoors().automatic().detectionDistance());

    final JsonObject locks = new JsonObject();
    locks.addProperty(KEY_LOCKS_ENABLED, config.locks().locksEnabled());
    locks.addProperty(KEY_LOCKPICKING_ENABLED, config.locks().lockpickingEnabled());
    locks.addProperty(KEY_KEYRING_CAPACITY, config.locks().keyringCapacity());
    locks.addProperty(KEY_DROP_LOCK_ON_BREAK, config.locks().dropLockOnBreak());
    locks.addProperty(KEY_MINIGAME_ENABLED, config.locks().picking().minigameEnabled());
    locks.add(KEY_PICK_DURATIONS, pickDurationsOf(config.locks().picking().durations()));

    final JsonObject knocking = new JsonObject();
    final KnockConfig knocks = config.knocking().knocks();
    final DoorbellConfig doorbells = config.knocking().doorbells();
    knocking.addProperty(KEY_KNOCKING_ENABLED, knocks.enabled());
    knocking.addProperty(KEY_KNOCK_RADIUS, knocks.radius());
    knocking.addProperty(KEY_KNOCK_VOLUME, knocks.volume());
    knocking.addProperty(KEY_DOORBELLS_ENABLED, doorbells.enabled());
    knocking.addProperty(KEY_DOORBELL_RADIUS, doorbells.radius());
    knocking.addProperty(KEY_DOORBELL_VOLUME, doorbells.volume());
    knocking.addProperty(KEY_DOORBELL_COOLDOWN, doorbells.cooldownTicks());

    final JsonObject advancements = new JsonObject();
    advancements.addProperty(KEY_ADVANCEMENT_GOAL_XP, config.advancements().goalXp());
    advancements.addProperty(KEY_ADVANCEMENT_CHALLENGE_XP, config.advancements().challengeXp());

    final JsonObject loot = new JsonObject();
    loot.addProperty(KEY_WORLD_LOOT_ENABLED, config.loot().worldLootEnabled());
    loot.addProperty(KEY_WORLD_LOOT_WEIGHT, config.loot().worldLootWeight());
    loot.addProperty(KEY_LOCK_LOOT_ENABLED, config.loot().lockLootEnabled());
    loot.addProperty(KEY_PICK_LOOT_ENABLED, config.loot().pickLootEnabled());

    final JsonObject root = new JsonObject();
    root.add(KEY_MULTI_BLOCK, multiBlock);
    root.add(KEY_SLIDING_DOORS, slidingDoors);
    root.add(KEY_LOCKS, locks);
    root.add(KEY_KNOCKING, knocking);
    root.add(KEY_ADVANCEMENTS, advancements);
    root.add(KEY_LOOT, loot);
    return GSON.toJson(root);
  }

  public static Optional<MoreDoorsConfig> fromJson(final String json) {
    final JsonObject root;
    try {
      root = GSON.fromJson(json, JsonObject.class);
    } catch (final JsonParseException ex) {
      return Optional.empty();
    }
    if (root == null) {
      return Optional.empty();
    }
    return Optional.of(
        new MoreDoorsConfig(
            readMultiBlock(readObject(root, KEY_MULTI_BLOCK)),
            readSlidingDoors(readObject(root, KEY_SLIDING_DOORS)),
            readLocks(readObject(root, KEY_LOCKS)),
            readKnocking(readObject(root, KEY_KNOCKING)),
            readAdvancements(readObject(root, KEY_ADVANCEMENTS)),
            readLoot(readObject(root, KEY_LOOT))));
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
        readInt(object, KEY_SLIDE_TICKS_PER_BLOCK, SlidingDoorConfig.DEFAULT_SLIDE_TICKS_PER_BLOCK),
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

  private static LootConfig readLoot(final JsonObject object) {
    return new LootConfig(
        readBoolean(object, KEY_WORLD_LOOT_ENABLED, LootConfig.DEFAULT_WORLD_LOOT_ENABLED),
        readInt(object, KEY_WORLD_LOOT_WEIGHT, LootConfig.DEFAULT_WORLD_LOOT_WEIGHT),
        readBoolean(object, KEY_LOCK_LOOT_ENABLED, LootConfig.DEFAULT_LOCK_LOOT_ENABLED),
        readBoolean(object, KEY_PICK_LOOT_ENABLED, LootConfig.DEFAULT_PICK_LOOT_ENABLED));
  }

  private static JsonObject readObject(final JsonObject root, final String key) {
    if (root == null) {
      return null;
    }
    final JsonElement element = root.get(key);
    return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
  }

  private static int readInt(final JsonObject object, final String key, final int fallback) {
    return readNumber(object, key, fallback, JsonElement::getAsInt);
  }

  private static <T> T readNumber(
      final JsonObject object,
      final String key,
      final T fallback,
      final Function<JsonElement, T> reader) {
    final JsonElement element = primitive(object, key);
    if (element == null || !element.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    try {
      return reader.apply(element);
    } catch (final NumberFormatException ex) {
      return fallback;
    }
  }

  private static boolean readBoolean(
      final JsonObject object, final String key, final boolean fallback) {
    final JsonElement element = primitive(object, key);
    if (element == null || !element.getAsJsonPrimitive().isBoolean()) {
      return fallback;
    }
    return element.getAsBoolean();
  }

  private static JsonElement primitive(final JsonObject object, final String key) {
    if (object == null) {
      return null;
    }
    final JsonElement element = object.get(key);
    return element != null && element.isJsonPrimitive() ? element : null;
  }
}
