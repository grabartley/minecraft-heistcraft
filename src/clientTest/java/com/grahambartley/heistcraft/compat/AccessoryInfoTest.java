package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class AccessoryInfoTest {

  private static Item doorbell;
  private static Item gateLever;
  private static Item locksmithBench;
  private static final Map<LockMetal, Item> keyholes = new EnumMap<>(LockMetal.class);

  @BeforeAll
  static void registerLockItems() {
    TestLocks.registerUnbound();
    doorbell = new Item(new Item.Settings());
    gateLever = new Item(new Item.Settings());
    locksmithBench = new Item(new Item.Settings());
    for (final LockMetal metal : LockMetal.softestFirst()) {
      keyholes.put(metal, new Item(new Item.Settings()));
    }
  }

  private static AccessoryItems items() {
    return new AccessoryItems(doorbell, gateLever, locksmithBench, keyholes::get);
  }

  private static List<String> everyKey() {
    final List<String> keys =
        new ArrayList<>(
            List.of(
                AccessoryInfo.LOCK_FITTING_KEY,
                AccessoryInfo.LOCK_STARTS_UNLOCKED_KEY,
                AccessoryInfo.LOCK_STAYS_SHUT_KEY,
                AccessoryInfo.LOCK_GIVEN_BACK_KEY,
                AccessoryInfo.LOCK_CRAFTED_WITH_KEY_KEY,
                AccessoryInfo.LOCK_UPGRADED_KEY,
                AccessoryInfo.KEY_MATCHES_KEY,
                AccessoryInfo.KEY_TOGGLES_KEY,
                AccessoryInfo.KEY_WORKS_FROM_KEY,
                AccessoryInfo.KEY_COPYING_KEY,
                AccessoryInfo.KEY_FROM_LOCK_KEY,
                AccessoryInfo.KEY_FROM_COPYING_KEY,
                AccessoryInfo.KEYRING_FILLING_KEY,
                AccessoryInfo.KEYRING_ACCESS_KEY,
                AccessoryInfo.KEYRING_LIMITS_KEY,
                AccessoryInfo.LOCKPICK_STARTING_KEY,
                AccessoryInfo.LOCKPICK_PUZZLE_KEY,
                AccessoryInfo.LOCKPICK_METALS_KEY,
                AccessoryInfo.LOCKPICK_WEAR_KEY,
                AccessoryInfo.LOCKPICK_SUCCESS_KEY,
                AccessoryInfo.STEEL_PICK_RATING_KEY,
                AccessoryInfo.STEEL_PICK_SOURCE_KEY,
                AccessoryInfo.MASTER_PICK_RATING_KEY,
                AccessoryInfo.MASTER_PICK_SOURCE_KEY,
                AccessoryInfo.RATED_PICK_FIT_KEY,
                AccessoryInfo.DOORBELL_PLACING_KEY,
                AccessoryInfo.DOORBELL_CHIME_KEY,
                AccessoryInfo.DOORBELL_NO_SIGNAL_KEY));
    LockMetal.softestFirst().stream().map(AccessoryInfo::pickingKeyFor).forEach(keys::add);
    return keys;
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("everyKey")
  @DisplayName("every line an accessory page can show resolves through the language file")
  void everyLineResolvesThroughTheLanguageFile(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "the language file has no " + key);
  }

  @Test
  @DisplayName("every lock item, the keyring, the lockpick and the doorbell get exactly one page")
  void everyShippedAccessoryGetsOnePage() {
    final List<Item> expected = new ArrayList<>(LockItems.all());
    expected.add(doorbell);
    expected.add(gateLever);
    expected.add(locksmithBench);
    expected.addAll(keyholes.values());

    final List<Item> described =
        AccessoryInfo.forShippedItems(items()).stream().map(RecipeViewerInfo::item).toList();

    assertEquals(expected.size(), described.size());
    assertEquals(new HashSet<>(expected), new HashSet<>(described));
  }

  @Test
  @DisplayName("no two accessory pages share an id, so neither viewer drops one of them")
  void everyPageHasItsOwnId() {
    final List<Identifier> ids =
        AccessoryInfo.forShippedItems(items()).stream().map(RecipeViewerInfo::id).toList();

    assertEquals(ids.size(), new HashSet<>(ids).size());
  }

  private static Stream<Arguments> pageIds() {
    return Stream.of(
        Arguments.of(AccessoryInfo.forLock(LockMetal.IRON), "/info/iron_lock"),
        Arguments.of(AccessoryInfo.forKey(LockMetal.GOLD), "/info/gold_key"),
        Arguments.of(AccessoryInfo.forKeyring(), "/info/keyring"),
        Arguments.of(AccessoryInfo.forLockpick(), "/info/lockpick"),
        Arguments.of(AccessoryInfo.forSteelPick(), "/info/steel_pick"),
        Arguments.of(AccessoryInfo.forMasterPick(), "/info/master_pick"),
        Arguments.of(AccessoryInfo.forDoorbell(new Item(new Item.Settings())), "/info/doorbell"));
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("pageIds")
  @DisplayName("an accessory page id starts with a slash, so EMI files it as synthetic")
  void aPageIdIsSynthetic(final RecipeViewerInfo page, final String path) {
    assertEquals(Identifier.of("heistcraft", path), page.id());
  }

  private static Stream<Arguments> pickableSweetSpots() {
    return Stream.of(
        Arguments.of(LockMetal.GOLD, "21 degrees"),
        Arguments.of(LockMetal.COPPER, "13 degrees"),
        Arguments.of(LockMetal.IRON, "7 degrees"),
        Arguments.of(LockMetal.DIAMOND, "5 degrees"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("pickableSweetSpots")
  @DisplayName("a pickable lock tells the player how wide its sweet spot is")
  void aPickableLockNamesItsSweetSpot(final LockMetal metal, final String width) {
    final List<String> page = english(AccessoryInfo.forLock(metal));

    assertTrue(page.stream().anyMatch(line -> line.contains(width)), metal + " reads " + page);
  }

  @Test
  @DisplayName("a netherite lock says it cannot be picked and is upgraded, not crafted with a key")
  void aNetheriteLockCannotBePickedAndIsUpgraded() {
    final RecipeViewerInfo page = AccessoryInfo.forLock(LockMetal.NETHERITE);

    assertTrue(page.lines().contains(Text.translatable(AccessoryInfo.LOCK_UPGRADED_KEY)));
    assertFalse(page.lines().contains(Text.translatable(AccessoryInfo.LOCK_CRAFTED_WITH_KEY_KEY)));
    assertTrue(
        english(page).stream().anyMatch(line -> line.contains("No lockpick can open")),
        "a netherite lock does not say it cannot be picked");
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(value = LockMetal.class, names = "NETHERITE", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("a crafted lock says crafting it by hand also gives a key")
  void aCraftedLockComesWithAKey(final LockMetal metal) {
    final RecipeViewerInfo page = AccessoryInfo.forLock(metal);

    assertTrue(page.lines().contains(Text.translatable(AccessoryInfo.LOCK_CRAFTED_WITH_KEY_KEY)));
    assertFalse(page.lines().contains(Text.translatable(AccessoryInfo.LOCK_UPGRADED_KEY)));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(LockMetal.class)
  @DisplayName("every lock says it starts unlocked and how its key locks it")
  void everyLockSaysItStartsUnlocked(final LockMetal metal) {
    assertTrue(
        AccessoryInfo.forLock(metal)
            .lines()
            .contains(Text.translatable(AccessoryInfo.LOCK_STARTS_UNLOCKED_KEY)));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(value = LockMetal.class, names = "NETHERITE", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("every key a lock can come with carries the same lines")
  void everyKeySaysTheSameThing(final LockMetal metal) {
    assertEquals(AccessoryInfo.forKey(LockMetal.IRON).lines(), AccessoryInfo.forKey(metal).lines());
  }

  @Test
  @DisplayName("a netherite key says it only comes from copying, since no lock is made with one")
  void aNetheriteKeyComesFromCopying() {
    final RecipeViewerInfo page = AccessoryInfo.forKey(LockMetal.NETHERITE);

    assertTrue(page.lines().contains(Text.translatable(AccessoryInfo.KEY_FROM_COPYING_KEY)));
    assertFalse(page.lines().contains(Text.translatable(AccessoryInfo.KEY_FROM_LOCK_KEY)));
  }

  private static Stream<Arguments> tickCounts() {
    return Stream.of(
        Arguments.of(40, "2"),
        Arguments.of(30, "1.5"),
        Arguments.of(20, "1"),
        Arguments.of(5, "0.25"));
  }

  @ParameterizedTest(name = "{0} ticks")
  @MethodSource("tickCounts")
  @DisplayName("a tick count reads as plain seconds, with no rounding and no trailing zeros")
  void ticksReadAsSeconds(final int ticks, final String seconds) {
    assertEquals(seconds, AccessoryInfo.seconds(ticks));
  }

  @Test
  @DisplayName("the keyring page gives the default capacity")
  void theKeyringGivesItsDefaultCapacity() {
    assertTrue(
        english(AccessoryInfo.forKeyring()).stream()
            .anyMatch(line -> line.contains("holds 12 keys by default")));
  }

  @Test
  @DisplayName("the doorbell page gives the default range and cooldown and says it sends no signal")
  void theDoorbellGivesItsDefaults() {
    final RecipeViewerInfo page = AccessoryInfo.forDoorbell(doorbell);
    final List<String> lines = english(page);

    assertTrue(
        lines.stream().anyMatch(line -> line.contains("within 24 blocks")), lines.toString());
    assertTrue(lines.stream().anyMatch(line -> line.contains("for 2 seconds")), lines.toString());
    assertTrue(page.lines().contains(Text.translatable(AccessoryInfo.DOORBELL_NO_SIGNAL_KEY)));
  }

  @Test
  @DisplayName("every line reads in full, with each placeholder filled and none left over")
  void everyLineFillsItsPlaceholders() {
    for (final RecipeViewerInfo page : AccessoryInfo.forShippedItems(items())) {
      for (final String line : english(page)) {
        assertFalse(line.contains("%"), page.name() + " reads " + line);
      }
    }
  }

  private static List<String> english(final RecipeViewerInfo page) {
    return page.lines().stream().map(AccessoryInfoTest::english).toList();
  }

  private static String english(final Text line) {
    final TranslatableTextContent content = (TranslatableTextContent) line.getContent();
    final String template = EnglishText.shipped().get(content.getKey()).getAsString();
    final Object[] args = content.getArgs();
    assertEquals(
        args.length,
        template.split("%s", -1).length - 1,
        content.getKey() + " has a different number of placeholders than arguments");
    return String.format(template, args);
  }
}
