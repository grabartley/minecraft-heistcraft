package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.PickDurations;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.config.PickingViolation;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.util.stream.Stream;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class LockOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(
              false, true, 20, false, new PickingConfig(new PickDurations(10, 20, 30, 40), false)),
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return LockOptions.section().option(id).orElseThrow();
  }

  private static Stream<Arguments> readings() {
    return Stream.of(
        Arguments.of(LockOptions.LOCKS_ENABLED, "false"),
        Arguments.of(LockOptions.LOCKPICKING_ENABLED, "true"),
        Arguments.of(LockOptions.KEYRING_CAPACITY, "20"),
        Arguments.of(LockOptions.DROP_LOCK_ON_BREAK, "false"),
        Arguments.of(LockOptions.pickDurationIdOf(PickTier.GOLD), "10"),
        Arguments.of(LockOptions.pickDurationIdOf(PickTier.COPPER), "20"),
        Arguments.of(LockOptions.pickDurationIdOf(PickTier.IRON), "30"),
        Arguments.of(LockOptions.pickDurationIdOf(PickTier.DIAMOND), "40"),
        Arguments.of(LockOptions.MINIGAME_ENABLED, "false"));
  }

  private static Stream<Arguments> flips() {
    return Stream.of(
        Arguments.of(LockOptions.LOCKS_ENABLED, "true"),
        Arguments.of(LockOptions.LOCKPICKING_ENABLED, "false"),
        Arguments.of(LockOptions.KEYRING_CAPACITY, "64"),
        Arguments.of(LockOptions.DROP_LOCK_ON_BREAK, "true"),
        Arguments.of(LockOptions.pickDurationIdOf(PickTier.GOLD), "15"),
        Arguments.of(LockOptions.pickDurationIdOf(PickTier.DIAMOND), "400"),
        Arguments.of(LockOptions.MINIGAME_ENABLED, "true"));
  }

  @ParameterizedTest
  @MethodSource("readings")
  @DisplayName("each lock option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @MethodSource("flips")
  @DisplayName("each lock option changes its own value and nothing else")
  void changesOnlyItsOwnValue(final String id, final String value) {
    final MoreDoorsConfig changed =
        (MoreDoorsConfig)
            assertInstanceOf(ConfigChange.Accepted.class, option(id).propose(CUSTOM, value))
                .value();

    for (final ConfigOption<MoreDoorsConfig> other : LockOptions.options()) {
      assertEquals(
          other.id().equals(id) ? value : other.displayValue(CUSTOM),
          other.displayValue(changed),
          other.id());
    }
  }

  @Test
  @DisplayName("keyring capacity accepts exactly the range its record clamps to")
  void keyringCapacityMatchesTheRecord() {
    final IntOption<?> capacity =
        assertInstanceOf(IntOption.class, option(LockOptions.KEYRING_CAPACITY));

    assertEquals(LockConfig.SMALLEST_KEYRING_CAPACITY, capacity.min());
    assertEquals(LockConfig.LARGEST_KEYRING_CAPACITY, capacity.max());
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("each pick time is at least one tick and has no ceiling")
  void pickTimesMatchTheRecord(final PickTier tier) {
    final IntOption<?> duration =
        assertInstanceOf(IntOption.class, option(LockOptions.pickDurationIdOf(tier)));

    assertEquals(PickDurations.FEWEST_TICKS, duration.min());
    assertEquals(IntOption.UNBOUNDED, duration.max());
  }

  @Test
  @DisplayName("a softer metal slower to pick than a harder one is refused with that rule")
  void refusesAnInvertedPickOrder() {
    final ConfigChange.Rejected<?> rejected =
        assertInstanceOf(
            ConfigChange.Rejected.class,
            option(LockOptions.pickDurationIdOf(PickTier.GOLD))
                .propose(MoreDoorsConfig.DEFAULT, "1000"));

    assertEquals(
        PickingViolation.HARDER_METAL_PICKS_FASTER.translationKey(),
        assertInstanceOf(TranslatableTextContent.class, rejected.reason().getContent()).getKey());
  }

  @Test
  @DisplayName("a pick time sits under the locks section, nested by metal")
  void pickTimesNestByMetal() {
    assertEquals("locks.pickDuration.gold", LockOptions.pickDurationIdOf(PickTier.GOLD));
  }
}
