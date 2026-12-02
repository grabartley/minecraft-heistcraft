package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigSerializerTest {

  private static HeistCraftConfig parse(final String json) {
    return ConfigSerializer.fromJson(json).orElseThrow();
  }

  @Test
  @DisplayName("a config written out and read back is the config that went in")
  void roundTripPreservesEverything() {
    final HeistCraftConfig original =
        HeistCraftConfig.DEFAULT
            .withMultiBlock(
                new MultiBlockConfig(
                    MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                    3,
                    MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                    2,
                    false))
            .withSlidingDoors(new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 7)))
            .withLocks(
                new LockConfig(
                    false,
                    true,
                    5,
                    false,
                    new PickingConfig(new PickDurations(10, 20, 30, 40), false)))
            .withKnocking(
                new KnockingConfig(
                    new KnockConfig(false, 9, 55), new DoorbellConfig(false, 40, 30, 7)))
            .withAdvancements(new AdvancementConfig(75, 0))
            .withLoot(new LootConfig(false, 250, false, true));

    assertEquals(original, parse(ConfigSerializer.toJson(original)));
  }

  @Test
  @DisplayName("a file written before the loot section loads the shipped loot")
  void aFileWithoutLootLoadsTheDefaults() {
    assertEquals(LootConfig.DEFAULT, parse("{\"advancements\":{\"advancementGoalXp\":5}}").loot());
  }

  @Test
  @DisplayName("a loot weight outside the range is clamped on load")
  void outOfRangeLootWeightIsClampedOnLoad() {
    assertEquals(500, parse("{\"loot\":{\"worldLootWeight\":9000}}").loot().worldLootWeight());
  }

  @Test
  @DisplayName("a file written before the advancements section loads the shipped experience")
  void aFileWithoutAdvancementsLoadsTheDefaults() {
    assertEquals(
        AdvancementConfig.DEFAULT,
        parse("{\"knocking\":{\"knockingEnabled\":false}}").advancements());
  }

  @Test
  @DisplayName("experience outside the range is clamped on load")
  void outOfRangeExperienceIsClampedOnLoad() {
    assertEquals(
        new AdvancementConfig(0, 1000),
        parse("{\"advancements\":{\"advancementGoalXp\":-5,\"advancementChallengeXp\":9000}}")
            .advancements());
  }

  @Test
  @DisplayName("a file written before knock radius and volume existed keeps its toggles")
  void aFileWithOnlyKnockingTogglesLoadsTheShippedReach() {
    final HeistCraftConfig config =
        parse("{\"knocking\":{\"knockingEnabled\":false,\"doorbellsEnabled\":false}}");

    assertEquals(
        new KnockingConfig(
            KnockConfig.DEFAULT.withEnabled(false), DoorbellConfig.DEFAULT.withEnabled(false)),
        config.knocking());
  }

  @Test
  @DisplayName("a hand edited knock radius, volume, or cooldown out of range is clamped on load")
  void outOfRangeKnockingValuesAreClampedOnLoad() {
    final HeistCraftConfig config =
        parse(
            "{\"knocking\":{\"knockRadius\":999,\"knockVolume\":0,"
                + "\"doorbellRadius\":-4,\"doorbellVolume\":500,\"doorbellCooldown\":99999}}");

    assertEquals(SoundReach.LARGEST_RADIUS, config.knocking().knocks().radius());
    assertEquals(SoundReach.QUIETEST_VOLUME, config.knocking().knocks().volume());
    assertEquals(SoundReach.SMALLEST_RADIUS, config.knocking().doorbells().radius());
    assertEquals(SoundReach.LOUDEST_VOLUME, config.knocking().doorbells().volume());
    assertEquals(
        DoorbellConfig.LONGEST_COOLDOWN_TICKS, config.knocking().doorbells().cooldownTicks());
  }

  @Test
  @DisplayName("the defaults round trip, so a freshly written file reloads unchanged")
  void defaultsRoundTrip() {
    assertEquals(
        HeistCraftConfig.DEFAULT, parse(ConfigSerializer.toJson(HeistCraftConfig.DEFAULT)));
  }

  @Test
  @DisplayName("the file is pretty printed, so a server owner can edit it by hand")
  void outputIsPrettyPrinted() {
    final String json = ConfigSerializer.toJson(HeistCraftConfig.DEFAULT);

    assertTrue(json.contains("\n"));
    assertTrue(json.contains("  "));
  }

  @Test
  @DisplayName("an empty object yields every default rather than zeroes")
  void emptyObjectYieldsDefaults() {
    assertEquals(HeistCraftConfig.DEFAULT, parse("{}"));
  }

  @Test
  @DisplayName("a section that is present but empty yields that section's defaults")
  void emptySectionYieldsSectionDefaults() {
    assertEquals(HeistCraftConfig.DEFAULT, parse("{\"multiBlock\":{},\"locks\":{}}"));
  }

  @Test
  @DisplayName("a file written before lockpicking existed loads with the shipped pick settings")
  void aFileWithoutPickingLoadsTheDefaults() {
    final HeistCraftConfig config = parse("{\"locks\":{\"keyringCapacity\":5}}");

    assertEquals(PickDurations.DEFAULT, config.locks().picking().durations());
    assertEquals(PickDurations.DEFAULT, config.locks().picking().durations());
    assertEquals(5, config.locks().keyringCapacity());
    assertEquals(
        PickingConfig.DEFAULT_MINIGAME_ENABLED, config.locks().picking().minigameEnabled());
  }

  @Test
  @DisplayName("a hand edited tier that picks faster than a softer metal is reconciled on load")
  void aHarderMetalPickingFasterIsReconciledOnLoad() {
    final HeistCraftConfig config =
        parse(
            "{\"locks\":{\"pickDurations\":{\"gold\":160,\"copper\":100,"
                + "\"iron\":60,\"diamond\":40}}}");

    assertEquals(new PickDurations(160, 160, 160, 160), config.locks().picking().durations());
  }

  @Test
  @DisplayName("a file written when picks broke on a roll still loads, minus the option that went")
  void aFileFromTheBreakChanceDaysStillLoads() {
    final HeistCraftConfig config =
        parse("{\"locks\":{\"pickBreakChance\":4.0,\"keyringCapacity\":7}}");

    assertEquals(7, config.locks().keyringCapacity());
    assertEquals(PickDurations.DEFAULT, config.locks().picking().durations());
  }

  @Test
  @DisplayName("a missing option keeps its default while its neighbours are read")
  void missingOptionKeepsItsDefault() {
    final HeistCraftConfig config = parse("{\"multiBlock\":{\"maxDoorWidth\":2}}");

    assertEquals(MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT, config.multiBlock().maxDoorHeight());
    assertEquals(2, config.multiBlock().maxDoorWidth());
  }

  @Test
  @DisplayName("a file written before minimums existed loads with the default minimums")
  void aFileWithoutMinimumsLoadsTheDefaults() {
    final HeistCraftConfig config =
        parse("{\"multiBlock\":{\"maxDoorHeight\":4,\"maxDoorWidth\":3}}");

    assertEquals(MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT, config.multiBlock().minDoorHeight());
    assertEquals(MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH, config.multiBlock().minDoorWidth());
    assertEquals(4, config.multiBlock().maxDoorHeight());
    assertEquals(3, config.multiBlock().maxDoorWidth());
  }

  @Test
  @DisplayName("a hand edited minimum above its maximum is reconciled on load")
  void aMinimumAboveItsMaximumIsReconciledOnLoad() {
    final HeistCraftConfig config =
        parse(
            "{\"multiBlock\":{\"minDoorHeight\":5,\"maxDoorHeight\":3,"
                + "\"minDoorWidth\":5,\"maxDoorWidth\":2}}");

    assertEquals(3, config.multiBlock().minDoorHeight());
    assertEquals(3, config.multiBlock().maxDoorHeight());
    assertEquals(2, config.multiBlock().minDoorWidth());
    assertEquals(2, config.multiBlock().maxDoorWidth());
  }

  @Test
  @DisplayName("a number below its floor is raised on load, and a large one is taken as given")
  void valuesBelowTheirFloorAreRaisedOnLoad() {
    final HeistCraftConfig config =
        parse("{\"multiBlock\":{\"maxDoorHeight\":99,\"maxDoorWidth\":0}}");

    assertEquals(99, config.multiBlock().maxDoorHeight(), "a large height is the operator's call");
    assertEquals(1, config.multiBlock().maxDoorWidth(), "a width below the floor is raised to it");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"multiBlock\":{\"maxDoorHeight\":\"tall\"}}",
        "{\"multiBlock\":{\"maxDoorHeight\":true}}",
        "{\"multiBlock\":{\"maxDoorHeight\":null}}",
        "{\"multiBlock\":{\"maxDoorHeight\":[3]}}",
        "{\"multiBlock\":{\"maxDoorHeight\":{\"value\":3}}}"
      })
  @DisplayName("an option of the wrong type falls back to its default instead of failing the load")
  void wrongTypedOptionFallsBackToDefault(final String json) {
    assertEquals(
        MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT, parse(json).multiBlock().maxDoorHeight());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"{\"locks\":\"on\"}", "{\"locks\":[]}", "{\"locks\":3}", "{\"locks\":null}"})
  @DisplayName("a section of the wrong type falls back to that section's defaults")
  void wrongTypedSectionFallsBackToDefaults(final String json) {
    assertEquals(LockConfig.DEFAULT, parse(json).locks());
  }

  @Test
  @DisplayName("unknown options are ignored, so an old or hand-edited file still loads")
  void unknownOptionsAreIgnored() {
    assertEquals(HeistCraftConfig.DEFAULT, parse("{\"somethingElse\":1,\"locks\":{\"legacy\":2}}"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   ", "not json", "{", "[1,2,3]", "\"just a string\"", "42"})
  @DisplayName("text that is not a config object is reported as unreadable rather than guessed at")
  void unreadableTextIsRejected(final String json) {
    assertEquals(Optional.empty(), ConfigSerializer.fromJson(json));
  }

  @Test
  @DisplayName("a file written before automatic doors existed opens them on approach")
  void aFileWithoutAutomaticOptionsLoadsTheDefaults() {
    final HeistCraftConfig loaded =
        ConfigSerializer.fromJson("{\"slidingDoors\": {\"slidingDoorsEnabled\": false}}")
            .orElseThrow();

    assertEquals(new SlidingDoorConfig(false), loaded.slidingDoors());
  }

  @Test
  @DisplayName("a file that still holds the retired slide time setting loads and ignores it")
  void aFileWithTheRetiredSlideTimeLoads() {
    final HeistCraftConfig loaded =
        ConfigSerializer.fromJson(
                "{\"slidingDoors\": {\"slidingDoorsEnabled\": false, \"slideTicksPerBlock\": 12,"
                    + " \"automaticDetectionDistance\": 5}}")
            .orElseThrow();

    assertEquals(
        new SlidingDoorConfig(false, AutomaticDoorConfig.DEFAULT.withDetectionDistance(5)),
        loaded.slidingDoors());
    assertEquals(HeistCraftConfig.DEFAULT.locks(), loaded.locks());
  }

  @Test
  @DisplayName("a hand edited detection distance out of range is clamped on load")
  void anOutOfRangeDetectionDistanceIsClampedOnLoad() {
    final HeistCraftConfig loaded =
        ConfigSerializer.fromJson("{\"slidingDoors\": {\"automaticDetectionDistance\": 40}}")
            .orElseThrow();

    assertEquals(
        AutomaticDoorConfig.FARTHEST_DETECTION_DISTANCE,
        loaded.slidingDoors().automatic().detectionDistance());
  }
}
