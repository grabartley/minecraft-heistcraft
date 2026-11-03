package com.grahambartley.moredoors.vault.loot;

import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import net.minecraft.util.math.random.Random;

public final class BoxLockRules {

  public static final float ORDINARY_LOCK_CHANCE = 0.35f;

  private BoxLockRules() {}

  public static BoxLock roll(
      final DepositBoxKind kind, final List<LockMetal> siteMetals, final Random random) {
    final LockMetal top = siteMetals.getLast();
    return switch (kind) {
      case TOP -> BoxLock.of(top);
      case BONUS -> BoxLock.of(top).harder();
      case RESCUE -> BoxLock.NONE;
      case ORDINARY ->
          random.nextFloat() < ORDINARY_LOCK_CHANCE
              ? BoxLock.of(siteMetals.get(random.nextInt(siteMetals.size())))
              : BoxLock.NONE;
    };
  }
}
