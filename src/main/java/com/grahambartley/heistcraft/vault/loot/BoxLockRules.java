package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.List;
import net.minecraft.util.math.random.Random;

public final class BoxLockRules {

  public static final float ORDINARY_LOCK_CHANCE = 0.35f;

  private BoxLockRules() {}

  public static BoxLock roll(final DepositBoxKind kind, final VaultType type, final Random random) {
    final List<LockMetal> siteMetals = type.metals();
    return switch (kind) {
      case TOP -> BoxLock.of(type.topMetal());
      case BONUS -> BoxLock.of(type.topMetal()).harder();
      case CREW -> BoxLock.TWIN;
      case RESCUE, LOCKER -> BoxLock.NONE;
      case ORDINARY ->
          random.nextFloat() < ORDINARY_LOCK_CHANCE
              ? BoxLock.of(siteMetals.get(random.nextInt(siteMetals.size())))
              : BoxLock.NONE;
    };
  }
}
