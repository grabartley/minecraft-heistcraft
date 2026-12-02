package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import com.grahambartley.heistcraft.config.SoundReach;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KnockingOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withKnocking(
          new KnockingConfig(new KnockConfig(false, 12, 60), new DoorbellConfig(true, 30, 45, 90)));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return KnockingOptions.section().option(id).orElseThrow();
  }

  private static Stream<Arguments> readings() {
    return Stream.of(
        Arguments.of(KnockingOptions.KNOCKING_ENABLED, "false"),
        Arguments.of(KnockingOptions.KNOCK_RADIUS, "12"),
        Arguments.of(KnockingOptions.KNOCK_VOLUME, "60"),
        Arguments.of(KnockingOptions.DOORBELLS_ENABLED, "true"),
        Arguments.of(KnockingOptions.DOORBELL_RADIUS, "30"),
        Arguments.of(KnockingOptions.DOORBELL_VOLUME, "45"),
        Arguments.of(KnockingOptions.DOORBELL_COOLDOWN, "90"));
  }

  private static Stream<Arguments> changes() {
    return Stream.of(
        Arguments.of(KnockingOptions.KNOCKING_ENABLED, "true"),
        Arguments.of(KnockingOptions.KNOCK_RADIUS, "40"),
        Arguments.of(KnockingOptions.KNOCK_VOLUME, "5"),
        Arguments.of(KnockingOptions.DOORBELLS_ENABLED, "false"),
        Arguments.of(KnockingOptions.DOORBELL_RADIUS, "1"),
        Arguments.of(KnockingOptions.DOORBELL_VOLUME, "100"),
        Arguments.of(KnockingOptions.DOORBELL_COOLDOWN, "0"));
  }

  private static Stream<Arguments> ranges() {
    return Stream.of(
        Arguments.of(
            KnockingOptions.KNOCK_RADIUS, SoundReach.SMALLEST_RADIUS, SoundReach.LARGEST_RADIUS),
        Arguments.of(
            KnockingOptions.KNOCK_VOLUME, SoundReach.QUIETEST_VOLUME, SoundReach.LOUDEST_VOLUME),
        Arguments.of(
            KnockingOptions.DOORBELL_RADIUS, SoundReach.SMALLEST_RADIUS, SoundReach.LARGEST_RADIUS),
        Arguments.of(
            KnockingOptions.DOORBELL_VOLUME, SoundReach.QUIETEST_VOLUME, SoundReach.LOUDEST_VOLUME),
        Arguments.of(
            KnockingOptions.DOORBELL_COOLDOWN,
            DoorbellConfig.SHORTEST_COOLDOWN_TICKS,
            DoorbellConfig.LONGEST_COOLDOWN_TICKS));
  }

  @ParameterizedTest
  @MethodSource("readings")
  @DisplayName("each knocking option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @MethodSource("changes")
  @DisplayName("each knocking option changes its own value and nothing else")
  void changesOnlyItsOwnValue(final String id, final String value) {
    final HeistCraftConfig changed =
        (HeistCraftConfig)
            assertInstanceOf(ConfigChange.Accepted.class, option(id).propose(CUSTOM, value))
                .value();

    for (final ConfigOption<HeistCraftConfig> other : ServerConfigOptions.all()) {
      assertEquals(
          other.id().equals(id) ? value : other.displayValue(CUSTOM),
          other.displayValue(changed),
          other.id());
    }
  }

  @ParameterizedTest
  @MethodSource("ranges")
  @DisplayName("each number accepts exactly the range its record clamps to")
  void numbersMatchTheirRecords(final String id, final int min, final int max) {
    final IntOption<?> number = assertInstanceOf(IntOption.class, option(id));

    assertEquals(min, number.min());
    assertEquals(max, number.max());
  }

  @ParameterizedTest
  @MethodSource("ranges")
  @DisplayName("a number past its ceiling is refused rather than clamped")
  void numbersPastTheirCeilingAreRefused(final String id, final int min, final int max) {
    assertInstanceOf(
        ConfigChange.Rejected.class, option(id).propose(CUSTOM, Integer.toString(max + 1)));
  }

  @Test
  @DisplayName("every knocking option sits under the knocking section")
  void everyOptionBelongsToTheSection() {
    assertEquals(7, KnockingOptions.options().size());
    for (final ConfigOption<HeistCraftConfig> option : KnockingOptions.options()) {
      assertEquals(KnockingOptions.SECTION, option.id().substring(0, option.id().indexOf('.')));
    }
  }
}
