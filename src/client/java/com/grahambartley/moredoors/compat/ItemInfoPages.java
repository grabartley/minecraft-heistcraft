package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.knock.Doorbells;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockpickItem;
import com.grahambartley.moredoors.lock.PickTiers;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.SharedConstants;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class ItemInfoPages {

  public static final String LOCK_PREFIX = "more-doors.info.lock.";
  public static final String LOCK_FITTING_KEY = LOCK_PREFIX + "fitting";
  public static final String LOCK_LATCHING_KEY = LOCK_PREFIX + "latching";
  public static final String LOCK_HOLDS_KEY = LOCK_PREFIX + "holds";
  public static final String LOCK_RECOVERY_KEY = LOCK_PREFIX + "recovery";
  public static final String LOCK_CRAFTED_KEY = LOCK_PREFIX + "crafted";
  public static final String LOCK_UPGRADED_KEY = LOCK_PREFIX + "upgraded";
  public static final String LOCK_PICKABLE_KEY = LOCK_PREFIX + "pickable";
  public static final String LOCK_UNPICKABLE_KEY = LOCK_PREFIX + "unpickable";

  public static final String KEY_PREFIX = "more-doors.info.key.";
  public static final String KEY_MATCHING_KEY = KEY_PREFIX + "matching";
  public static final String KEY_REACH_KEY = KEY_PREFIX + "reach";
  public static final String KEY_COPYING_KEY = KEY_PREFIX + "copying";

  public static final String KEYRING_PREFIX = "more-doors.info.keyring.";
  public static final String KEYRING_LOADING_KEY = KEYRING_PREFIX + "loading";
  public static final String KEYRING_ACCESS_KEY = KEYRING_PREFIX + "access";
  public static final String KEYRING_NESTING_KEY = KEYRING_PREFIX + "nesting";
  public static final String KEYRING_DESTROYED_KEY = KEYRING_PREFIX + "destroyed";

  public static final String LOCKPICK_PREFIX = "more-doors.info.lockpick.";
  public static final String LOCKPICK_STARTING_KEY = LOCKPICK_PREFIX + "starting";
  public static final String LOCKPICK_DIFFICULTY_KEY = LOCKPICK_PREFIX + "difficulty";
  public static final String LOCKPICK_WEAR_KEY = LOCKPICK_PREFIX + "wear";
  public static final String LOCKPICK_RESULT_KEY = LOCKPICK_PREFIX + "result";

  public static final String DOORBELL_PREFIX = "more-doors.info.doorbell.";
  public static final String DOORBELL_PLACING_KEY = DOORBELL_PREFIX + "placing";
  public static final String DOORBELL_CHIME_KEY = DOORBELL_PREFIX + "chime";
  public static final String DOORBELL_NO_SIGNAL_KEY = DOORBELL_PREFIX + "no_signal";
  public static final String DOORBELL_COOLDOWN_KEY = DOORBELL_PREFIX + "cooldown";

  private ItemInfoPages() {}

  public static List<RecipeViewerInfo> registered() {
    return of(
        LockItems::lock,
        LockItems::key,
        LockItems.keyring(),
        LockItems.lockpick(),
        Doorbells.item());
  }

  public static List<RecipeViewerInfo> of(
      final Function<LockMetal, ? extends Item> locks,
      final Function<LockMetal, ? extends Item> keys,
      final Item keyring,
      final Item lockpick,
      final Item doorbell) {
    final List<RecipeViewerInfo> pages = new ArrayList<>();
    for (final LockMetal metal : LockMetal.softestFirst()) {
      pages.add(forLock(metal, locks.apply(metal)));
      pages.add(forKey(metal, keys.apply(metal)));
    }
    pages.add(forKeyring(keyring));
    pages.add(forLockpick(lockpick));
    pages.add(forDoorbell(doorbell));
    return List.copyOf(pages);
  }

  public static RecipeViewerInfo forLock(final LockMetal metal, final Item lock) {
    final List<Text> lines = new ArrayList<>();
    lines.add(Text.translatable(LOCK_FITTING_KEY));
    lines.add(Text.translatable(LOCK_LATCHING_KEY));
    lines.add(Text.translatable(LOCK_HOLDS_KEY));
    lines.add(Text.translatable(LOCK_RECOVERY_KEY));
    lines.add(
        Text.translatable(metal == LockMetal.NETHERITE ? LOCK_UPGRADED_KEY : LOCK_CRAFTED_KEY));
    lines.add(
        PickTiers.of(metal)
            .map(ItemInfoPages::pickableLine)
            .orElseGet(() -> Text.translatable(LOCK_UNPICKABLE_KEY)));
    return new RecipeViewerInfo(metal.lockName(), lock, lines);
  }

  public static RecipeViewerInfo forKey(final LockMetal metal, final Item key) {
    return new RecipeViewerInfo(
        metal.keyName(),
        key,
        List.of(
            Text.translatable(KEY_MATCHING_KEY),
            Text.translatable(KEY_REACH_KEY),
            Text.translatable(KEY_COPYING_KEY)));
  }

  public static RecipeViewerInfo forKeyring(final Item keyring) {
    return new RecipeViewerInfo(
        LockItems.KEYRING_NAME,
        keyring,
        List.of(
            Text.translatable(KEYRING_LOADING_KEY, LockConfig.DEFAULT_KEYRING_CAPACITY),
            Text.translatable(KEYRING_ACCESS_KEY),
            Text.translatable(KEYRING_NESTING_KEY),
            Text.translatable(KEYRING_DESTROYED_KEY)));
  }

  public static RecipeViewerInfo forLockpick(final Item lockpick) {
    return new RecipeViewerInfo(
        LockItems.LOCKPICK_NAME,
        lockpick,
        List.of(
            Text.translatable(LOCKPICK_STARTING_KEY),
            Text.translatable(LOCKPICK_DIFFICULTY_KEY),
            Text.translatable(LOCKPICK_WEAR_KEY, LockpickItem.PICKS_BEFORE_IT_SNAPS),
            Text.translatable(LOCKPICK_RESULT_KEY)));
  }

  public static RecipeViewerInfo forDoorbell(final Item doorbell) {
    return new RecipeViewerInfo(
        Doorbells.NAME,
        doorbell,
        List.of(
            Text.translatable(DOORBELL_PLACING_KEY),
            Text.translatable(DOORBELL_CHIME_KEY, DoorbellConfig.DEFAULT_RADIUS),
            Text.translatable(DOORBELL_NO_SIGNAL_KEY),
            Text.translatable(
                DOORBELL_COOLDOWN_KEY, seconds(DoorbellConfig.DEFAULT_COOLDOWN_TICKS))));
  }

  static String seconds(final int ticks) {
    return BigDecimal.valueOf(ticks)
        .divide(BigDecimal.valueOf(SharedConstants.TICKS_PER_SECOND))
        .stripTrailingZeros()
        .toPlainString();
  }

  private static Text pickableLine(final PickTier tier) {
    return Text.translatable(
        LOCK_PICKABLE_KEY, PuzzleDifficulty.of(tier).pins(), seconds(tier.defaultTicks()));
  }
}
