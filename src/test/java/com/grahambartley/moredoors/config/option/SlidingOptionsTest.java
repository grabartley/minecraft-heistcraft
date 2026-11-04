package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.AutomaticDoorConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SlidingOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      MoreDoorsConfig.DEFAULT.withSlidingDoors(
          new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 5)));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return SlidingOptions.section().option(id).orElseThrow();
  }

  private static Stream<Arguments> readings() {
    return Stream.of(
        Arguments.of(SlidingOptions.SLIDING_DOORS_ENABLED, "false"),
        Arguments.of(SlidingOptions.AUTOMATIC_OPENING_ENABLED, "false"),
        Arguments.of(SlidingOptions.AUTOMATIC_DETECTION_DISTANCE, "5"));
  }

  private static Stream<Arguments> changes() {
    return Stream.of(
        Arguments.of(SlidingOptions.SLIDING_DOORS_ENABLED, "true"),
        Arguments.of(SlidingOptions.AUTOMATIC_OPENING_ENABLED, "true"),
        Arguments.of(SlidingOptions.AUTOMATIC_DETECTION_DISTANCE, "1"),
        Arguments.of(SlidingOptions.AUTOMATIC_DETECTION_DISTANCE, "8"));
  }

  @ParameterizedTest
  @MethodSource("readings")
  @DisplayName("each sliding option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @MethodSource("changes")
  @DisplayName("each sliding option changes its own value and nothing else")
  void changesOnlyItsOwnValue(final String id, final String value) {
    final MoreDoorsConfig changed =
        (MoreDoorsConfig)
            assertInstanceOf(ConfigChange.Accepted.class, option(id).propose(CUSTOM, value))
                .value();

    assertEquals(value, option(id).displayValue(changed));
    for (final ConfigOption<MoreDoorsConfig> other : SlidingOptions.options()) {
      if (!other.id().equals(id)) {
        assertEquals(other.displayValue(CUSTOM), other.displayValue(changed), other.id());
      }
    }
    assertEquals(CUSTOM.multiBlock(), changed.multiBlock());
    assertEquals(CUSTOM.locks(), changed.locks());
    assertEquals(CUSTOM.knocking(), changed.knocking());
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "9", "-1"})
  @DisplayName("a detection distance outside the range the config allows is rejected")
  void anOutOfRangeDetectionDistanceIsRejected(final String value) {
    assertInstanceOf(
        ConfigChange.Rejected.class,
        option(SlidingOptions.AUTOMATIC_DETECTION_DISTANCE).propose(CUSTOM, value));
  }

  @Test
  @DisplayName("the detection distance option advertises the same range the config holds it to")
  void theDetectionRangeMatchesTheConfig() {
    final IntOption<MoreDoorsConfig> distance =
        assertInstanceOf(IntOption.class, option(SlidingOptions.AUTOMATIC_DETECTION_DISTANCE));

    assertEquals(AutomaticDoorConfig.NEAREST_DETECTION_DISTANCE, distance.min());
    assertEquals(AutomaticDoorConfig.FARTHEST_DETECTION_DISTANCE, distance.max());
  }

  @Test
  @DisplayName("the section is called sliding and holds exactly its three options")
  void theSectionHoldsItsOptions() {
    assertEquals("sliding", SlidingOptions.section().id());
    assertEquals(
        List.of(
            SlidingOptions.SLIDING_DOORS_ENABLED,
            SlidingOptions.AUTOMATIC_OPENING_ENABLED,
            SlidingOptions.AUTOMATIC_DETECTION_DISTANCE),
        SlidingOptions.options().stream().map(ConfigOption::id).toList());
  }
}
