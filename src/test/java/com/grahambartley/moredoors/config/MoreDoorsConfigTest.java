package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoreDoorsConfigTest {

  @Test
  @DisplayName("the default config is every feature section at its own defaults")
  void defaultIsComposedOfSectionDefaults() {
    assertSame(MultiBlockConfig.DEFAULT, MoreDoorsConfig.DEFAULT.multiBlock());
    assertSame(SlidingDoorConfig.DEFAULT, MoreDoorsConfig.DEFAULT.slidingDoors());
    assertSame(LockConfig.DEFAULT, MoreDoorsConfig.DEFAULT.locks());
    assertSame(KnockingConfig.DEFAULT, MoreDoorsConfig.DEFAULT.knocking());
  }

  @Test
  @DisplayName("a missing feature section falls back to that section's defaults")
  void missingSectionsFallBackToDefaults() {
    final MoreDoorsConfig config = new MoreDoorsConfig(null, null, null, null, null, null);

    assertEquals(MoreDoorsConfig.DEFAULT, config);
  }

  @Test
  @DisplayName("one missing section does not disturb the sections supplied alongside it")
  void oneMissingSectionLeavesTheRestAlone() {
    final LockConfig locks =
        new LockConfig(false, false, 7, false, new PickingConfig(PickDurations.DEFAULT, true));

    final MoreDoorsConfig config = new MoreDoorsConfig(null, null, locks, null, null, null);

    assertSame(locks, config.locks());
    assertSame(MultiBlockConfig.DEFAULT, config.multiBlock());
    assertSame(SlidingDoorConfig.DEFAULT, config.slidingDoors());
    assertSame(KnockingConfig.DEFAULT, config.knocking());
  }

  @Test
  @DisplayName("sections are kept as supplied when every one is present")
  void suppliedSectionsAreKept() {
    final MultiBlockConfig multiBlock =
        new MultiBlockConfig(
            MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
            3,
            MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
            2,
            false);
    final SlidingDoorConfig slidingDoors = new SlidingDoorConfig(false, 20);
    final LockConfig locks =
        new LockConfig(false, true, 7, true, new PickingConfig(PickDurations.DEFAULT, true));
    final KnockingConfig knocking =
        new KnockingConfig(
            KnockConfig.DEFAULT.withEnabled(true), DoorbellConfig.DEFAULT.withEnabled(false));

    final MoreDoorsConfig config =
        new MoreDoorsConfig(
            multiBlock,
            slidingDoors,
            locks,
            knocking,
            AdvancementConfig.DEFAULT,
            LootConfig.DEFAULT);

    assertSame(multiBlock, config.multiBlock());
    assertSame(slidingDoors, config.slidingDoors());
    assertSame(locks, config.locks());
    assertSame(knocking, config.knocking());
  }

  @Test
  @DisplayName("replacing the sizing section leaves every other section as it was")
  void replacingTheSizingSectionLeavesTheRestAlone() {
    final MoreDoorsConfig original =
        new MoreDoorsConfig(
            MultiBlockConfig.DEFAULT,
            new SlidingDoorConfig(false, 20),
            new LockConfig(false, true, 7, true, new PickingConfig(PickDurations.DEFAULT, true)),
            new KnockingConfig(
                KnockConfig.DEFAULT.withEnabled(true), DoorbellConfig.DEFAULT.withEnabled(false)),
            AdvancementConfig.DEFAULT,
            LootConfig.DEFAULT);
    final MultiBlockConfig replacement = new MultiBlockConfig(3, 4, 2, 4, false);

    final MoreDoorsConfig updated = original.withMultiBlock(replacement);

    assertSame(replacement, updated.multiBlock());
    assertSame(original.slidingDoors(), updated.slidingDoors());
    assertSame(original.locks(), updated.locks());
    assertSame(original.knocking(), updated.knocking());
  }

  @Test
  @DisplayName("replacing the knocking section leaves every other section as it was")
  void replacingTheKnockingSectionLeavesTheRestAlone() {
    final MoreDoorsConfig original =
        new MoreDoorsConfig(
            new MultiBlockConfig(3, 4, 2, 4, false),
            new SlidingDoorConfig(false, 20),
            new LockConfig(false, true, 7, true, new PickingConfig(PickDurations.DEFAULT, true)),
            KnockingConfig.DEFAULT,
            AdvancementConfig.DEFAULT,
            LootConfig.DEFAULT);
    final KnockingConfig replacement =
        new KnockingConfig(new KnockConfig(false, 5, 50), DoorbellConfig.DEFAULT);

    final MoreDoorsConfig updated = original.withKnocking(replacement);

    assertSame(replacement, updated.knocking());
    assertSame(original.multiBlock(), updated.multiBlock());
    assertSame(original.slidingDoors(), updated.slidingDoors());
    assertSame(original.locks(), updated.locks());
  }
}
