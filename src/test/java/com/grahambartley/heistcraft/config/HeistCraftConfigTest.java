package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistCraftConfigTest {

  @Test
  @DisplayName("the default config is every feature section at its own defaults")
  void defaultIsComposedOfSectionDefaults() {
    assertSame(MultiBlockConfig.DEFAULT, HeistCraftConfig.DEFAULT.multiBlock());
    assertSame(SlidingDoorConfig.DEFAULT, HeistCraftConfig.DEFAULT.slidingDoors());
    assertSame(LockConfig.DEFAULT, HeistCraftConfig.DEFAULT.locks());
    assertSame(KnockingConfig.DEFAULT, HeistCraftConfig.DEFAULT.knocking());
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
    final SlidingDoorConfig slidingDoors = new SlidingDoorConfig(false);
    final LockConfig locks =
        new LockConfig(false, true, 7, true, new PickingConfig(PickDurations.DEFAULT, true));
    final KnockingConfig knocking =
        new KnockingConfig(
            KnockConfig.DEFAULT.withEnabled(true), DoorbellConfig.DEFAULT.withEnabled(false));

    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT
            .withMultiBlock(multiBlock)
            .withSlidingDoors(slidingDoors)
            .withLocks(locks)
            .withKnocking(knocking);

    assertSame(multiBlock, config.multiBlock());
    assertSame(slidingDoors, config.slidingDoors());
    assertSame(locks, config.locks());
    assertSame(knocking, config.knocking());
  }

  @Test
  @DisplayName("replacing the sizing section leaves every other section as it was")
  void replacingTheSizingSectionLeavesTheRestAlone() {
    final HeistCraftConfig original =
        HeistCraftConfig.DEFAULT
            .withSlidingDoors(new SlidingDoorConfig(false))
            .withLocks(
                new LockConfig(
                    false, true, 7, true, new PickingConfig(PickDurations.DEFAULT, true)))
            .withKnocking(
                new KnockingConfig(
                    KnockConfig.DEFAULT.withEnabled(true),
                    DoorbellConfig.DEFAULT.withEnabled(false)));
    final MultiBlockConfig replacement = new MultiBlockConfig(3, 4, 2, 4, false);

    final HeistCraftConfig updated = original.withMultiBlock(replacement);

    assertSame(replacement, updated.multiBlock());
    assertSame(original.slidingDoors(), updated.slidingDoors());
    assertSame(original.locks(), updated.locks());
    assertSame(original.knocking(), updated.knocking());
  }

  @Test
  @DisplayName("replacing the knocking section leaves every other section as it was")
  void replacingTheKnockingSectionLeavesTheRestAlone() {
    final HeistCraftConfig original =
        HeistCraftConfig.DEFAULT
            .withMultiBlock(new MultiBlockConfig(3, 4, 2, 4, false))
            .withSlidingDoors(new SlidingDoorConfig(false))
            .withLocks(
                new LockConfig(
                    false, true, 7, true, new PickingConfig(PickDurations.DEFAULT, true)));
    final KnockingConfig replacement =
        new KnockingConfig(new KnockConfig(false, 5, 50), DoorbellConfig.DEFAULT);

    final HeistCraftConfig updated = original.withKnocking(replacement);

    assertSame(replacement, updated.knocking());
    assertSame(original.multiBlock(), updated.multiBlock());
    assertSame(original.slidingDoors(), updated.slidingDoors());
    assertSame(original.locks(), updated.locks());
  }
}
