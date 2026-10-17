package com.grahambartley.moredoors.compat;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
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
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ItemInfoPagesTest {

  private static final Pattern PLACEHOLDER = Pattern.compile("%s");

  private static Item doorbell;

  @BeforeAll
  static void registerItems() {
    TestLocks.registerUnbound();
    doorbell = new Item(new Item.Settings());
  }

  private static List<RecipeViewerInfo> pages() {
    return ItemInfoPages.of(
        LockItems::lock, LockItems::key, LockItems.keyring(), LockItems.lockpick(), doorbell);
  }

  private static Stream<Arguments> everyLine() {
    return pages().stream()
        .flatMap(page -> page.lines().stream().map(line -> Arguments.of(page.name(), line)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("everyLine")
  @DisplayName("every line resolves through the language file with exactly the values it fills")
  void everyLineResolvesWithItsValues(final String page, final Text line) {
    final TranslatableTextContent content = (TranslatableTextContent) line.getContent();

    assertTrue(EnglishText.hasTextFor(content.getKey()), "no text for " + content.getKey());
    final String english = EnglishText.shipped().get(content.getKey()).getAsString();
    assertEquals(
        PLACEHOLDER.matcher(english).results().count(),
        content.getArgs().length,
        content.getKey() + " fills a different number of values than it is given");
  }

  @Test
  @DisplayName("one page per lock and key, then the keyring, the lockpick and the doorbell")
  void onePagePerItem() {
    assertEquals(
        List.of(
            "gold_lock",
            "gold_key",
            "copper_lock",
            "copper_key",
            "iron_lock",
            "iron_key",
            "diamond_lock",
            "diamond_key",
            "netherite_lock",
            "netherite_key",
            "keyring",
            "lockpick",
            "doorbell"),
        pages().stream().map(RecipeViewerInfo::name).toList());
  }

  @Test
  @DisplayName("every page id is distinct and synthetic, so EMI drops none and logs no error")
  void everyPageIdIsDistinctAndSynthetic() {
    final List<Identifier> ids = pages().stream().map(RecipeViewerInfo::id).toList();

    assertEquals(ids.size(), ids.stream().distinct().count());
    assertTrue(ids.stream().allMatch(id -> id.getPath().startsWith("/info/")));
  }

  @Test
  @DisplayName("each page is attached to the item it describes")
  void eachPageIsAttachedToItsItem() {
    final List<RecipeViewerInfo> pages = pages();

    assertSame(LockItems.lock(LockMetal.IRON), pages.get(4).item());
    assertSame(LockItems.key(LockMetal.IRON), pages.get(5).item());
    assertSame(LockItems.keyring(), pages.get(10).item());
    assertSame(LockItems.lockpick(), pages.get(11).item());
    assertSame(doorbell, pages.get(12).item());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"GOLD, 3, 2", "COPPER, 4, 3", "IRON, 5, 5", "DIAMOND, 6, 8"})
  @DisplayName("a pickable lock gives the pins and default timer the README lists for its metal")
  void aPickableLockGivesItsDifficulty(
      final LockMetal metal, final int pins, final String seconds) {
    final RecipeViewerInfo page = ItemInfoPages.forLock(metal, LockItems.lock(metal));

    assertArrayEquals(
        new Object[] {pins, seconds}, argsOf(page, ItemInfoPages.LOCK_PICKABLE_KEY).orElseThrow());
    assertTrue(keysOf(page).contains(ItemInfoPages.LOCK_CRAFTED_KEY));
    assertFalse(keysOf(page).contains(ItemInfoPages.LOCK_UNPICKABLE_KEY));
    assertFalse(keysOf(page).contains(ItemInfoPages.LOCK_UPGRADED_KEY));
  }

  @Test
  @DisplayName("a netherite lock says it cannot be picked and is upgraded, never crafted")
  void aNetheriteLockCannotBePicked() {
    final List<String> keys =
        keysOf(ItemInfoPages.forLock(LockMetal.NETHERITE, LockItems.lock(LockMetal.NETHERITE)));

    assertTrue(keys.contains(ItemInfoPages.LOCK_UNPICKABLE_KEY));
    assertTrue(keys.contains(ItemInfoPages.LOCK_UPGRADED_KEY));
    assertFalse(keys.contains(ItemInfoPages.LOCK_PICKABLE_KEY));
    assertFalse(keys.contains(ItemInfoPages.LOCK_CRAFTED_KEY));
  }

  @Test
  @DisplayName("every lock explains fitting, latching, what it holds shut, and getting it back")
  void everyLockExplainsTheBasics() {
    for (final LockMetal metal : LockMetal.values()) {
      assertTrue(
          keysOf(ItemInfoPages.forLock(metal, LockItems.lock(metal)))
              .containsAll(
                  List.of(
                      ItemInfoPages.LOCK_FITTING_KEY,
                      ItemInfoPages.LOCK_LATCHING_KEY,
                      ItemInfoPages.LOCK_HOLDS_KEY,
                      ItemInfoPages.LOCK_RECOVERY_KEY)),
          metal + " lock leaves out a basic line");
    }
  }

  @Test
  @DisplayName("every key says what it opens, where it works from, and how to copy it")
  void everyKeyExplainsItself() {
    for (final LockMetal metal : LockMetal.values()) {
      assertEquals(
          List.of(
              ItemInfoPages.KEY_MATCHING_KEY,
              ItemInfoPages.KEY_REACH_KEY,
              ItemInfoPages.KEY_COPYING_KEY),
          keysOf(ItemInfoPages.forKey(metal, LockItems.key(metal))));
    }
  }

  @Test
  @DisplayName("the keyring gives the README's default capacity of twelve keys")
  void theKeyringGivesItsDefaultCapacity() {
    assertArrayEquals(
        new Object[] {12},
        argsOf(ItemInfoPages.forKeyring(LockItems.keyring()), ItemInfoPages.KEYRING_LOADING_KEY)
            .orElseThrow());
  }

  @Test
  @DisplayName("the lockpick gives the README's twenty-four points of condition")
  void theLockpickGivesItsCondition() {
    assertArrayEquals(
        new Object[] {24},
        argsOf(ItemInfoPages.forLockpick(LockItems.lockpick()), ItemInfoPages.LOCKPICK_WEAR_KEY)
            .orElseThrow());
  }

  @Test
  @DisplayName("the doorbell gives the README's defaults: heard within 24 blocks, down 2 seconds")
  void theDoorbellGivesItsDefaults() {
    final RecipeViewerInfo page = ItemInfoPages.forDoorbell(doorbell);

    assertArrayEquals(
        new Object[] {24}, argsOf(page, ItemInfoPages.DOORBELL_CHIME_KEY).orElseThrow());
    assertArrayEquals(
        new Object[] {"2"}, argsOf(page, ItemInfoPages.DOORBELL_COOLDOWN_KEY).orElseThrow());
    assertTrue(keysOf(page).contains(ItemInfoPages.DOORBELL_NO_SIGNAL_KEY));
  }

  @ParameterizedTest(name = "{0} ticks")
  @CsvSource({"40, 2", "30, 1.5", "160, 8", "1, 0.05"})
  @DisplayName("ticks read as seconds without a trailing zero")
  void ticksReadAsSeconds(final int ticks, final String seconds) {
    assertEquals(seconds, ItemInfoPages.seconds(ticks));
  }

  private static List<String> keysOf(final RecipeViewerInfo page) {
    return page.lines().stream()
        .map(line -> ((TranslatableTextContent) line.getContent()).getKey())
        .toList();
  }

  private static Optional<Object[]> argsOf(final RecipeViewerInfo page, final String key) {
    return page.lines().stream()
        .map(line -> (TranslatableTextContent) line.getContent())
        .filter(content -> content.getKey().equals(key))
        .findFirst()
        .map(TranslatableTextContent::getArgs);
  }
}
