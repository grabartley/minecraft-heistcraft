package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigJsonSectionsTest {

  private static Stream<Arguments> sections() {
    return Stream.of(
        Arguments.of(
            ConfigJsonSections.MULTI_BLOCK,
            MoreDoorsConfig.DEFAULT.withMultiBlock(new MultiBlockConfig(2, 3, 1, 2, false))),
        Arguments.of(
            ConfigJsonSections.SLIDING_DOORS,
            MoreDoorsConfig.DEFAULT.withSlidingDoors(
                new SlidingDoorConfig(false, 20, new AutomaticDoorConfig(false, 7)))),
        Arguments.of(
            ConfigJsonSections.LOCKS,
            MoreDoorsConfig.DEFAULT.withLocks(
                new LockConfig(
                    false,
                    false,
                    3,
                    false,
                    new PickingConfig(new PickDurations(1, 2, 3, 4), true)))),
        Arguments.of(
            ConfigJsonSections.KNOCKING,
            MoreDoorsConfig.DEFAULT.withKnocking(
                new KnockingConfig(
                    new KnockConfig(false, 3, 25), new DoorbellConfig(true, 60, 90, 0)))),
        Arguments.of(
            ConfigJsonSections.ADVANCEMENTS,
            MoreDoorsConfig.DEFAULT.withAdvancements(new AdvancementConfig(0, 1000))),
        Arguments.of(
            ConfigJsonSections.LOOT,
            MoreDoorsConfig.DEFAULT.withLoot(new LootConfig(false, 7, true, false))),
        Arguments.of(
            ConfigJsonSections.HATCHES,
            MoreDoorsConfig.DEFAULT.withHatches(new HatchConfig(false))));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("a section reads back exactly what it wrote")
  void roundTrips(final ConfigJsonSection<?> section, final MoreDoorsConfig config) {
    final JsonObject root = new JsonObject();

    section.writeTo(root, config);

    assertEquals(config, section.readFrom(root, MoreDoorsConfig.DEFAULT));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("a saved config from before the section existed reads as the section's defaults")
  void aMissingSectionIsTheDefault(final ConfigJsonSection<?> section) {
    assertEquals(
        MoreDoorsConfig.DEFAULT, section.readFrom(new JsonObject(), MoreDoorsConfig.DEFAULT));
  }
}
