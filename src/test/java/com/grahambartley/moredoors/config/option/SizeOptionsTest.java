package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.BoundsViolation;
import com.grahambartley.moredoors.config.DoorBounds;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import java.util.stream.Stream;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class SizeOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      MoreDoorsConfig.DEFAULT.withMultiBlock(new MultiBlockConfig(3, 7, 2, 6, false));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return SizeOptions.section().option(id).orElseThrow();
  }

  private static Stream<Arguments> readings() {
    return Stream.of(
        Arguments.of("size.minDoorHeight", "3"),
        Arguments.of("size.maxDoorHeight", "7"),
        Arguments.of("size.minDoorWidth", "2"),
        Arguments.of("size.maxDoorWidth", "6"),
        Arguments.of("size.splitWideDoorsIntoDoubleDoors", "false"));
  }

  private static Stream<Arguments> floors() {
    return Stream.of(
        Arguments.of("size.minDoorHeight", DoorBounds.LOWEST_HEIGHT),
        Arguments.of("size.maxDoorHeight", DoorBounds.LOWEST_HEIGHT),
        Arguments.of("size.minDoorWidth", DoorBounds.NARROWEST_WIDTH),
        Arguments.of("size.maxDoorWidth", DoorBounds.NARROWEST_WIDTH));
  }

  @ParameterizedTest
  @MethodSource("readings")
  @DisplayName("each size option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @MethodSource("readings")
  @DisplayName("each size option writes back the value it reads")
  void writesWhatItReads(final String id, final String value) {
    final ConfigChange<MoreDoorsConfig> change = option(id).propose(CUSTOM, value);

    assertEquals(CUSTOM, assertInstanceOf(ConfigChange.Accepted.class, change).value());
  }

  @ParameterizedTest
  @MethodSource("floors")
  @DisplayName("each bound accepts nothing below the floor its record enforces, and has no ceiling")
  void boundsMatchTheRecord(final String id, final int floor) {
    final IntOption<MoreDoorsConfig> bound = assertInstanceOf(IntOption.class, option(id));

    assertEquals(floor, bound.min());
    assertEquals(IntOption.UNBOUNDED, bound.max());
  }

  @Test
  @DisplayName("a raised maximum lands in the config")
  void writesABound() {
    final MoreDoorsConfig changed =
        (MoreDoorsConfig)
            assertInstanceOf(
                    ConfigChange.Accepted.class,
                    option("size.maxDoorHeight").propose(MoreDoorsConfig.DEFAULT, "9"))
                .value();

    assertEquals(9, changed.multiBlock().maxDoorHeight());
  }

  @ParameterizedTest
  @CsvSource({
    "size.minDoorHeight,6,MIN_HEIGHT_ABOVE_MAX_HEIGHT",
    "size.maxDoorHeight,1,",
    "size.minDoorWidth,6,MIN_WIDTH_ABOVE_MAX_WIDTH"
  })
  @DisplayName("a bound that would cross its partner is refused with the rule it breaks")
  void refusesACrossedBound(final String id, final String value, final BoundsViolation rule) {
    final ConfigChange.Rejected<?> rejected =
        assertInstanceOf(
            ConfigChange.Rejected.class, option(id).propose(MoreDoorsConfig.DEFAULT, value));
    final String key =
        assertInstanceOf(TranslatableTextContent.class, rejected.reason().getContent()).getKey();

    assertEquals(rule == null ? IntOption.AT_LEAST_KEY : rule.translationKey(), key);
  }
}
