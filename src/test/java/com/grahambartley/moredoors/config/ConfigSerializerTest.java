package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigSerializerTest {

  private static MoreDoorsConfig parse(final String json) {
    return ConfigSerializer.fromJson(json).orElseThrow();
  }

  @Test
  @DisplayName("a config written out and read back is the config that went in")
  void roundTripPreservesEverything() {
    final MoreDoorsConfig original =
        new MoreDoorsConfig(
            new MultiBlockConfig(
                MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                3,
                MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                2,
                false),
            new SlidingDoorConfig(false),
            new LockConfig(
                false,
                true,
                5,
                false,
                new PickingConfig(new PickDurations(10, 20, 30, 40), 0.75f, false)),
            new KnockingConfig(true, false));

    assertEquals(original, parse(ConfigSerializer.toJson(original)));
  }

  @Test
  @DisplayName("the defaults round trip, so a freshly written file reloads unchanged")
  void defaultsRoundTrip() {
    assertEquals(MoreDoorsConfig.DEFAULT, parse(ConfigSerializer.toJson(MoreDoorsConfig.DEFAULT)));
  }

  @Test
  @DisplayName("the file is pretty printed, so a server owner can edit it by hand")
  void outputIsPrettyPrinted() {
    final String json = ConfigSerializer.toJson(MoreDoorsConfig.DEFAULT);

    assertTrue(json.contains("\n"));
    assertTrue(json.contains("  "));
  }

  @Test
  @DisplayName("an empty object yields every default rather than zeroes")
  void emptyObjectYieldsDefaults() {
    assertEquals(MoreDoorsConfig.DEFAULT, parse("{}"));
  }

  @Test
  @DisplayName("a section that is present but empty yields that section's defaults")
  void emptySectionYieldsSectionDefaults() {
    assertEquals(MoreDoorsConfig.DEFAULT, parse("{\"multiBlock\":{},\"locks\":{}}"));
  }

  @Test
  @DisplayName("a file written before lockpicking existed loads with the shipped pick settings")
  void aFileWithoutPickingLoadsTheDefaults() {
    final MoreDoorsConfig config = parse("{\"locks\":{\"keyringCapacity\":5}}");

    assertEquals(PickDurations.DEFAULT, config.locks().picking().durations());
    assertEquals(PickingConfig.DEFAULT_BREAK_CHANCE, config.locks().picking().breakChance());
    assertEquals(5, config.locks().keyringCapacity());
    assertEquals(
        PickingConfig.DEFAULT_MINIGAME_ENABLED, config.locks().picking().minigameEnabled());
  }

  @Test
  @DisplayName("a hand edited tier that picks faster than a softer metal is reconciled on load")
  void aHarderMetalPickingFasterIsReconciledOnLoad() {
    final MoreDoorsConfig config =
        parse(
            "{\"locks\":{\"pickDurations\":{\"gold\":160,\"copper\":100,"
                + "\"iron\":60,\"diamond\":40}}}");

    assertEquals(new PickDurations(160, 160, 160, 160), config.locks().picking().durations());
  }

  @Test
  @DisplayName("a hand edited break chance outside its range is pulled back in on load")
  void aBreakChanceOutOfRangeIsClampedOnLoad() {
    assertEquals(
        1.0f, parse("{\"locks\":{\"pickBreakChance\":4.0}}").locks().picking().breakChance());
    assertEquals(
        0.0f, parse("{\"locks\":{\"pickBreakChance\":-4.0}}").locks().picking().breakChance());
  }

  @Test
  @DisplayName("a missing option keeps its default while its neighbours are read")
  void missingOptionKeepsItsDefault() {
    final MoreDoorsConfig config = parse("{\"multiBlock\":{\"maxDoorWidth\":2}}");

    assertEquals(MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT, config.multiBlock().maxDoorHeight());
    assertEquals(2, config.multiBlock().maxDoorWidth());
  }

  @Test
  @DisplayName("a file written before minimums existed loads with the default minimums")
  void aFileWithoutMinimumsLoadsTheDefaults() {
    final MoreDoorsConfig config =
        parse("{\"multiBlock\":{\"maxDoorHeight\":4,\"maxDoorWidth\":3}}");

    assertEquals(MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT, config.multiBlock().minDoorHeight());
    assertEquals(MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH, config.multiBlock().minDoorWidth());
    assertEquals(4, config.multiBlock().maxDoorHeight());
    assertEquals(3, config.multiBlock().maxDoorWidth());
  }

  @Test
  @DisplayName("a hand edited minimum above its maximum is reconciled on load")
  void aMinimumAboveItsMaximumIsReconciledOnLoad() {
    final MoreDoorsConfig config =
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
    final MoreDoorsConfig config =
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
    assertEquals(MoreDoorsConfig.DEFAULT, parse("{\"somethingElse\":1,\"locks\":{\"legacy\":2}}"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   ", "not json", "{", "[1,2,3]", "\"just a string\"", "42"})
  @DisplayName("text that is not a config object is reported as unreadable rather than guessed at")
  void unreadableTextIsRejected(final String json) {
    assertEquals(Optional.empty(), ConfigSerializer.fromJson(json));
  }
}
