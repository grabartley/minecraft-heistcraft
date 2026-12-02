package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class LockItems {

  public static final String KEYRING_NAME = "keyring";
  public static final String LOCKPICK_NAME = "lockpick";
  public static final String STEEL_PICK_NAME = "steel_pick";
  public static final String MASTER_PICK_NAME = "master_pick";
  public static final String ALARM_TUMBLER_NAME = "alarm_tumbler";
  public static final int LOCK_STACK_SIZE = 1;
  public static final int KEYRING_STACK_SIZE = 1;

  private static final Map<LockMetal, LockItem> LOCKS = new EnumMap<>(LockMetal.class);
  private static final Map<LockMetal, KeyItem> KEYS = new EnumMap<>(LockMetal.class);

  private static KeyringItem keyring;
  private static LockpickItem lockpick;
  private static LockpickItem steelPick;
  private static LockpickItem masterPick;
  private static AlarmTumblerItem alarmTumbler;

  private LockItems() {}

  public static void register() {
    register(new MinecraftLockRegistrations());
  }

  public static synchronized void register(final LockRegistrations registrations) {
    if (registrations == null) {
      throw new IllegalArgumentException("A lock catalogue needs somewhere to register its items");
    }
    LOCKS.clear();
    KEYS.clear();
    for (final LockMetal metal : LockMetal.softestFirst()) {
      LOCKS.put(
          metal,
          registered(
              registrations,
              metal.lockName(),
              new LockItem(metal, new Item.Settings().maxCount(LOCK_STACK_SIZE))));
      KEYS.put(
          metal,
          registered(registrations, metal.keyName(), new KeyItem(metal, new Item.Settings())));
    }
    keyring =
        registered(
            registrations,
            KEYRING_NAME,
            new KeyringItem(new Item.Settings().maxCount(KEYRING_STACK_SIZE)));
    alarmTumbler =
        registered(registrations, ALARM_TUMBLER_NAME, new AlarmTumblerItem(new Item.Settings()));
    lockpick =
        registered(
            registrations,
            LOCKPICK_NAME,
            new LockpickItem(
                new Item.Settings(), PickTier.COPPER, LockpickItem.PICKS_BEFORE_IT_SNAPS));
    steelPick =
        registered(
            registrations,
            STEEL_PICK_NAME,
            new LockpickItem(
                new Item.Settings().rarity(Rarity.UNCOMMON),
                PickTier.IRON,
                LockpickItem.STEEL_PICK_DURABILITY));
    masterPick =
        registered(
            registrations,
            MASTER_PICK_NAME,
            new LockpickItem(
                new Item.Settings().rarity(Rarity.RARE),
                PickTier.DIAMOND,
                LockpickItem.MASTER_PICK_DURABILITY));
  }

  public static LockItem lock(final LockMetal metal) {
    return require(LOCKS.get(metal), "lock");
  }

  public static KeyItem key(final LockMetal metal) {
    return require(KEYS.get(metal), "key");
  }

  public static KeyringItem keyring() {
    return require(keyring, KEYRING_NAME);
  }

  public static AlarmTumblerItem alarmTumbler() {
    return require(alarmTumbler, "alarm tumbler");
  }

  public static LockpickItem lockpick() {
    return require(lockpick, LOCKPICK_NAME);
  }

  public static LockpickItem steelPick() {
    return require(steelPick, STEEL_PICK_NAME);
  }

  public static LockpickItem masterPick() {
    return require(masterPick, MASTER_PICK_NAME);
  }

  public static List<KeyItem> keys() {
    return LockMetal.softestFirst().stream().map(LockItems::key).toList();
  }

  public static List<Item> all() {
    final List<Item> items = new ArrayList<>();
    for (final LockMetal metal : LockMetal.softestFirst()) {
      items.add(lock(metal));
      items.add(key(metal));
    }
    items.add(alarmTumbler());
    items.add(keyring());
    items.add(lockpick());
    items.add(steelPick());
    items.add(masterPick());
    return List.copyOf(items);
  }

  private static <T extends Item> T registered(
      final LockRegistrations registrations, final String name, final T item) {
    registrations.registerItem(Identifier.of(HeistCraft.MOD_ID, name), item);
    return item;
  }

  private static <T> T require(final T item, final String what) {
    if (item == null) {
      throw new IllegalStateException("The " + what + " items are not registered yet");
    }
    return item;
  }
}
