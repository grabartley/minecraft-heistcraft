package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.knock.Doorbells;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickTiers;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class AccessoryInfo {

  public static final String KEY_PREFIX = "more-doors.info.";
  public static final String LOCK_FITTING_KEY = KEY_PREFIX + "lock.fitting";
  public static final String LOCK_STARTS_UNLOCKED_KEY = KEY_PREFIX + "lock.starts_unlocked";
  public static final String LOCK_STAYS_SHUT_KEY = KEY_PREFIX + "lock.stays_shut";
  public static final String LOCK_GIVEN_BACK_KEY = KEY_PREFIX + "lock.given_back";
  public static final String LOCK_CRAFTED_WITH_KEY_KEY = KEY_PREFIX + "lock.crafted_with_key";
  public static final String LOCK_UPGRADED_KEY = KEY_PREFIX + "lock.upgraded";
  public static final String LOCK_PICKING_KEY_PREFIX = KEY_PREFIX + "lock.picking.";
  public static final String KEY_MATCHES_KEY = KEY_PREFIX + "key.matches";
  public static final String KEY_TOGGLES_KEY = KEY_PREFIX + "key.toggles";
  public static final String KEY_WORKS_FROM_KEY = KEY_PREFIX + "key.works_from";
  public static final String KEY_COPYING_KEY = KEY_PREFIX + "key.copying";
  public static final String KEY_FROM_LOCK_KEY = KEY_PREFIX + "key.from_lock";
  public static final String KEYRING_FILLING_KEY = KEY_PREFIX + "keyring.filling";
  public static final String KEYRING_ACCESS_KEY = KEY_PREFIX + "keyring.access";
  public static final String KEYRING_LIMITS_KEY = KEY_PREFIX + "keyring.limits";
  public static final String LOCKPICK_STARTING_KEY = KEY_PREFIX + "lockpick.starting";
  public static final String LOCKPICK_PUZZLE_KEY = KEY_PREFIX + "lockpick.puzzle";
  public static final String LOCKPICK_METALS_KEY = KEY_PREFIX + "lockpick.metals";
  public static final String LOCKPICK_WEAR_KEY = KEY_PREFIX + "lockpick.wear";
  public static final String LOCKPICK_SUCCESS_KEY = KEY_PREFIX + "lockpick.success";
  public static final String DOORBELL_PLACING_KEY = KEY_PREFIX + "doorbell.placing";
  public static final String DOORBELL_CHIME_KEY = KEY_PREFIX + "doorbell.chime";
  public static final String DOORBELL_NO_SIGNAL_KEY = KEY_PREFIX + "doorbell.no_signal";

  private static final int TICKS_PER_SECOND = 20;

  private AccessoryInfo() {}

  public static List<RecipeViewerInfo> forShippedItems(final Item doorbell) {
    final List<RecipeViewerInfo> pages = new ArrayList<>();
    for (final LockMetal metal : LockMetal.softestFirst()) {
      pages.add(forLock(metal));
    }
    for (final LockMetal metal : LockMetal.softestFirst()) {
      pages.add(forKey(metal));
    }
    pages.add(forKeyring());
    pages.add(forLockpick());
    pages.add(forDoorbell(doorbell));
    return List.copyOf(pages);
  }

  public static RecipeViewerInfo forLock(final LockMetal metal) {
    return new RecipeViewerInfo(
        metal.lockName(),
        LockItems.lock(metal),
        List.of(
            Text.translatable(LOCK_FITTING_KEY),
            Text.translatable(LOCK_STARTS_UNLOCKED_KEY),
            Text.translatable(LOCK_STAYS_SHUT_KEY),
            Text.translatable(LOCK_GIVEN_BACK_KEY),
            Text.translatable(madeKeyFor(metal)),
            pickingLineFor(metal)));
  }

  public static RecipeViewerInfo forKey(final LockMetal metal) {
    return new RecipeViewerInfo(
        metal.keyName(),
        LockItems.key(metal),
        List.of(
            Text.translatable(KEY_MATCHES_KEY),
            Text.translatable(KEY_TOGGLES_KEY),
            Text.translatable(KEY_WORKS_FROM_KEY),
            Text.translatable(KEY_COPYING_KEY),
            Text.translatable(KEY_FROM_LOCK_KEY)));
  }

  public static RecipeViewerInfo forKeyring() {
    return new RecipeViewerInfo(
        LockItems.KEYRING_NAME,
        LockItems.keyring(),
        List.of(
            Text.translatable(KEYRING_FILLING_KEY),
            Text.translatable(KEYRING_ACCESS_KEY, LockConfig.DEFAULT_KEYRING_CAPACITY),
            Text.translatable(KEYRING_LIMITS_KEY)));
  }

  public static RecipeViewerInfo forLockpick() {
    return new RecipeViewerInfo(
        LockItems.LOCKPICK_NAME,
        LockItems.lockpick(),
        List.of(
            Text.translatable(LOCKPICK_STARTING_KEY),
            Text.translatable(LOCKPICK_PUZZLE_KEY),
            Text.translatable(LOCKPICK_METALS_KEY),
            Text.translatable(LOCKPICK_WEAR_KEY),
            Text.translatable(LOCKPICK_SUCCESS_KEY)));
  }

  public static RecipeViewerInfo forDoorbell(final Item doorbell) {
    return new RecipeViewerInfo(
        Doorbells.NAME,
        doorbell,
        List.of(
            Text.translatable(DOORBELL_PLACING_KEY),
            Text.translatable(
                DOORBELL_CHIME_KEY,
                DoorbellConfig.DEFAULT_RADIUS,
                DoorbellConfig.DEFAULT_COOLDOWN_TICKS / TICKS_PER_SECOND),
            Text.translatable(DOORBELL_NO_SIGNAL_KEY)));
  }

  public static String madeKeyFor(final LockMetal metal) {
    return metal == LockMetal.NETHERITE ? LOCK_UPGRADED_KEY : LOCK_CRAFTED_WITH_KEY_KEY;
  }

  public static String pickingKeyFor(final LockMetal metal) {
    return LOCK_PICKING_KEY_PREFIX + metal.metal();
  }

  public static Text pickingLineFor(final LockMetal metal) {
    return PickTiers.of(metal)
        .map(tier -> Text.translatable(pickingKeyFor(metal), PuzzleDifficulty.of(tier).pins()))
        .orElseGet(() -> Text.translatable(pickingKeyFor(metal)));
  }
}
