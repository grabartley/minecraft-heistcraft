package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.config.AlarmConfig;
import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.GateLeverConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.LocksmithConfig;
import com.grahambartley.moredoors.config.SwitchConfig;
import com.grahambartley.moredoors.fence.Fences;
import com.grahambartley.moredoors.gate.GateLevers;
import com.grahambartley.moredoors.keyhole.KeyholeSwitches;
import com.grahambartley.moredoors.knock.DoorbellBlock;
import com.grahambartley.moredoors.knock.Doorbells;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickTiers;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.locksmith.Locksmiths;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class AccessoryInfo {

  static final String KEY_PREFIX = "more-doors.info.";
  static final String LOCK_FITTING_KEY = KEY_PREFIX + "lock.fitting";
  static final String LOCK_STARTS_UNLOCKED_KEY = KEY_PREFIX + "lock.starts_unlocked";
  static final String LOCK_STAYS_SHUT_KEY = KEY_PREFIX + "lock.stays_shut";
  static final String LOCK_GIVEN_BACK_KEY = KEY_PREFIX + "lock.given_back";
  static final String LOCK_CRAFTED_WITH_KEY_KEY = KEY_PREFIX + "lock.crafted_with_key";
  static final String LOCK_UPGRADED_KEY = KEY_PREFIX + "lock.upgraded";
  static final String LOCK_PICKING_KEY_PREFIX = KEY_PREFIX + "lock.picking.";
  static final String KEY_MATCHES_KEY = KEY_PREFIX + "key.matches";
  static final String KEY_TOGGLES_KEY = KEY_PREFIX + "key.toggles";
  static final String KEY_WORKS_FROM_KEY = KEY_PREFIX + "key.works_from";
  static final String KEY_COPYING_KEY = KEY_PREFIX + "key.copying";
  static final String KEY_FROM_LOCK_KEY = KEY_PREFIX + "key.from_lock";
  static final String KEY_FROM_COPYING_KEY = KEY_PREFIX + "key.from_copying";
  static final String KEYRING_FILLING_KEY = KEY_PREFIX + "keyring.filling";
  static final String KEYRING_ACCESS_KEY = KEY_PREFIX + "keyring.access";
  static final String KEYRING_LIMITS_KEY = KEY_PREFIX + "keyring.limits";
  static final String LOCKPICK_STARTING_KEY = KEY_PREFIX + "lockpick.starting";
  static final String LOCKPICK_PUZZLE_KEY = KEY_PREFIX + "lockpick.puzzle";
  static final String LOCKPICK_METALS_KEY = KEY_PREFIX + "lockpick.metals";
  static final String LOCKPICK_WEAR_KEY = KEY_PREFIX + "lockpick.wear";
  static final String LOCKPICK_SUCCESS_KEY = KEY_PREFIX + "lockpick.success";
  static final String STEEL_PICK_RATING_KEY = KEY_PREFIX + "steel_pick.rating";
  static final String STEEL_PICK_SOURCE_KEY = KEY_PREFIX + "steel_pick.source";
  static final String MASTER_PICK_RATING_KEY = KEY_PREFIX + "master_pick.rating";
  static final String MASTER_PICK_SOURCE_KEY = KEY_PREFIX + "master_pick.source";
  static final String FENCE_WHO_KEY = KEY_PREFIX + "fence.who";
  static final String LOCK_OIL_KEY = KEY_PREFIX + "lock_oil";
  static final String SOFT_BOOTS_KEY = KEY_PREFIX + "soft_boots";
  static final String MANACLES_KEY = KEY_PREFIX + "manacles";
  static final String FENCE_SIGNET_KEY = KEY_PREFIX + "fence_signet";
  static final String RATED_PICK_FIT_KEY = KEY_PREFIX + "rated_pick.fit";
  static final String DOORBELL_PLACING_KEY = KEY_PREFIX + "doorbell.placing";
  static final String DOORBELL_CHIME_KEY = KEY_PREFIX + "doorbell.chime";
  static final String DOORBELL_NO_SIGNAL_KEY = KEY_PREFIX + "doorbell.no_signal";
  static final String KEYHOLE_CRAFTING_KEY = KEY_PREFIX + "keyhole.crafting";
  static final String KEYHOLE_BINDING_KEY = KEY_PREFIX + "keyhole.binding";
  static final String KEYHOLE_USING_KEY = KEY_PREFIX + "keyhole.using";
  static final String KEYHOLE_LOCKS_KEY = KEY_PREFIX + "keyhole.locks";
  static final String KEYHOLE_PICKING_KEY = KEY_PREFIX + "keyhole.picking";
  static final String KEYHOLE_UNPICKABLE_KEY = KEY_PREFIX + "keyhole.unpickable";
  static final String ALARM_CRAFTING_KEY = KEY_PREFIX + "alarm_tumbler.crafting";
  static final String ALARM_TRIGGER_KEY = KEY_PREFIX + "alarm_tumbler.trigger";
  static final String ALARM_REACH_KEY = KEY_PREFIX + "alarm_tumbler.reach";
  static final String ALARM_LOOKS_KEY = KEY_PREFIX + "alarm_tumbler.looks";
  static final String GATE_LEVER_LINKING_KEY = KEY_PREFIX + "gate_lever.linking";
  static final String GATE_LEVER_PULLING_KEY = KEY_PREFIX + "gate_lever.pulling";
  static final String GATE_LEVER_MANY_KEY = KEY_PREFIX + "gate_lever.many";
  static final String GATE_LEVER_NO_SIGNAL_KEY = KEY_PREFIX + "gate_lever.no_signal";
  static final String LOCKSMITH_BENCH_JOB_KEY = KEY_PREFIX + "locksmith_bench.job";
  static final String LOCKSMITH_BENCH_TRADES_KEY = KEY_PREFIX + "locksmith_bench.trades";
  static final String LOCKSMITH_BENCH_COPYING_KEY = KEY_PREFIX + "locksmith_bench.copying";

  private AccessoryInfo() {}

  public static List<RecipeViewerInfo> forShippedItems(final AccessoryItems items) {
    final List<RecipeViewerInfo> pages = new ArrayList<>();
    for (final LockMetal metal : LockMetal.softestFirst()) {
      pages.add(forLock(metal));
    }
    for (final LockMetal metal : LockMetal.softestFirst()) {
      pages.add(forKey(metal));
    }
    pages.add(forKeyring());
    pages.add(forLockpick());
    pages.add(forSteelPick());
    pages.add(forMasterPick());
    pages.add(forFenceItem("fence_ledger", Fences.ledgerItem(), FENCE_WHO_KEY));
    pages.add(forFenceItem("lock_oil", Fences.lockOil(), LOCK_OIL_KEY));
    pages.add(forFenceItem("soft_boots", Fences.softBoots(), SOFT_BOOTS_KEY));
    pages.add(forFenceItem("manacles", Fences.manacles(), MANACLES_KEY));
    pages.add(forFenceItem("fence_signet", Fences.signet(), FENCE_SIGNET_KEY));
    pages.add(forAlarmTumbler());
    pages.add(forDoorbell(items.doorbell()));
    pages.add(forGateLever(items.gateLever()));
    pages.add(forLocksmithBench(items.locksmithBench()));
    for (final LockMetal metal : LockMetal.softestFirst()) {
      pages.add(forKeyhole(metal, items.keyhole(metal)));
    }
    return List.copyOf(pages);
  }

  static RecipeViewerInfo forLock(final LockMetal metal) {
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

  static RecipeViewerInfo forKey(final LockMetal metal) {
    return new RecipeViewerInfo(
        metal.keyName(),
        LockItems.key(metal),
        List.of(
            Text.translatable(KEY_MATCHES_KEY),
            Text.translatable(KEY_TOGGLES_KEY),
            Text.translatable(KEY_WORKS_FROM_KEY),
            Text.translatable(KEY_COPYING_KEY),
            Text.translatable(keySourceFor(metal))));
  }

  static RecipeViewerInfo forKeyring() {
    return new RecipeViewerInfo(
        LockItems.KEYRING_NAME,
        LockItems.keyring(),
        List.of(
            Text.translatable(KEYRING_FILLING_KEY),
            Text.translatable(KEYRING_ACCESS_KEY, LockConfig.DEFAULT_KEYRING_CAPACITY),
            Text.translatable(KEYRING_LIMITS_KEY)));
  }

  static RecipeViewerInfo forLockpick() {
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

  static RecipeViewerInfo forFenceItem(final String name, final Item item, final String key) {
    return new RecipeViewerInfo(name, item, List.of(Text.translatable(key)));
  }

  static RecipeViewerInfo forSteelPick() {
    return new RecipeViewerInfo(
        LockItems.STEEL_PICK_NAME,
        LockItems.steelPick(),
        List.of(
            Text.translatable(STEEL_PICK_RATING_KEY),
            Text.translatable(RATED_PICK_FIT_KEY),
            Text.translatable(STEEL_PICK_SOURCE_KEY)));
  }

  static RecipeViewerInfo forMasterPick() {
    return new RecipeViewerInfo(
        LockItems.MASTER_PICK_NAME,
        LockItems.masterPick(),
        List.of(
            Text.translatable(MASTER_PICK_RATING_KEY),
            Text.translatable(RATED_PICK_FIT_KEY),
            Text.translatable(MASTER_PICK_SOURCE_KEY)));
  }

  static RecipeViewerInfo forDoorbell(final Item doorbell) {
    return new RecipeViewerInfo(
        Doorbells.NAME,
        doorbell,
        List.of(
            Text.translatable(DOORBELL_PLACING_KEY),
            Text.translatable(
                DOORBELL_CHIME_KEY,
                DoorbellConfig.DEFAULT_RADIUS,
                seconds(
                    Math.max(DoorbellBlock.PRESS_TICKS, DoorbellConfig.DEFAULT_COOLDOWN_TICKS))),
            Text.translatable(DOORBELL_NO_SIGNAL_KEY)));
  }

  static RecipeViewerInfo forGateLever(final Item gateLever) {
    return new RecipeViewerInfo(
        GateLevers.NAME,
        gateLever,
        List.of(
            Text.translatable(GATE_LEVER_LINKING_KEY, GateLeverConfig.DEFAULT_GATE_LEVER_RANGE),
            Text.translatable(GATE_LEVER_PULLING_KEY),
            Text.translatable(GATE_LEVER_MANY_KEY),
            Text.translatable(GATE_LEVER_NO_SIGNAL_KEY)));
  }

  static RecipeViewerInfo forLocksmithBench(final Item bench) {
    return new RecipeViewerInfo(
        Locksmiths.BENCH_NAME,
        bench,
        List.of(
            Text.translatable(LOCKSMITH_BENCH_JOB_KEY),
            Text.translatable(LOCKSMITH_BENCH_TRADES_KEY),
            Text.translatable(
                LOCKSMITH_BENCH_COPYING_KEY, LocksmithConfig.DEFAULT_KEY_COPY_EMERALDS)));
  }

  static RecipeViewerInfo forAlarmTumbler() {
    return new RecipeViewerInfo(
        LockItems.ALARM_TUMBLER_NAME,
        LockItems.alarmTumbler(),
        List.of(
            Text.translatable(ALARM_CRAFTING_KEY),
            Text.translatable(ALARM_TRIGGER_KEY, AlarmConfig.DEFAULT_ALARM_RADIUS),
            Text.translatable(ALARM_REACH_KEY, AlarmConfig.DEFAULT_ALARM_DOORBELL_RADIUS),
            Text.translatable(ALARM_LOOKS_KEY)));
  }

  static RecipeViewerInfo forKeyhole(final LockMetal metal, final Item keyhole) {
    return new RecipeViewerInfo(
        KeyholeSwitches.nameOf(metal),
        keyhole,
        List.of(
            Text.translatable(KEYHOLE_CRAFTING_KEY),
            Text.translatable(KEYHOLE_BINDING_KEY),
            Text.translatable(KEYHOLE_USING_KEY, seconds(SwitchConfig.DEFAULT_KEYHOLE_PULSE_TICKS)),
            Text.translatable(KEYHOLE_LOCKS_KEY),
            Text.translatable(
                PickTiers.isPickable(metal) ? KEYHOLE_PICKING_KEY : KEYHOLE_UNPICKABLE_KEY)));
  }

  static String seconds(final int ticks) {
    return BigDecimal.valueOf(ticks)
        .divide(BigDecimal.valueOf(SharedConstants.TICKS_PER_SECOND))
        .stripTrailingZeros()
        .toPlainString();
  }

  static String madeKeyFor(final LockMetal metal) {
    return metal == LockMetal.NETHERITE ? LOCK_UPGRADED_KEY : LOCK_CRAFTED_WITH_KEY_KEY;
  }

  static String keySourceFor(final LockMetal metal) {
    return metal == LockMetal.NETHERITE ? KEY_FROM_COPYING_KEY : KEY_FROM_LOCK_KEY;
  }

  static String pickingKeyFor(final LockMetal metal) {
    return LOCK_PICKING_KEY_PREFIX + metal.metal();
  }

  static Text pickingLineFor(final LockMetal metal) {
    return PickTiers.of(metal)
        .map(
            tier -> Text.translatable(pickingKeyFor(metal), PuzzleDifficulty.of(tier).sweetWidth()))
        .orElseGet(() -> Text.translatable(pickingKeyFor(metal)));
  }
}
