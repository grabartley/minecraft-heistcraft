package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RecipeViewerInfoTest {

  private static List<String> everyKey() {
    return List.of(
        RecipeViewerInfo.SIZING_KEY,
        RecipeViewerInfo.SPLITTING_KEY,
        RecipeViewerInfo.SWING_KEY,
        RecipeViewerInfo.ONE_ITEM_KEY,
        RecipeViewerInfo.OPENS_BY_HAND_KEY,
        RecipeViewerInfo.REDSTONE_ONLY_KEY,
        RecipeViewerInfo.SHORT_LEAF_KEY,
        RecipeViewerInfo.BOTH_WAYS_KEY,
        RecipeViewerInfo.RETURNS_TO_REST_KEY,
        RecipeViewerInfo.SLIDES_KEY,
        RecipeViewerInfo.NEEDS_WALL_KEY,
        RecipeViewerInfo.RISES_KEY,
        RecipeViewerInfo.OPENS_BY_HAND_NOT_VILLAGERS_KEY,
        RecipeViewerInfo.FLUSH_KEY,
        RecipeViewerInfo.DYED_KEY,
        RecipeViewerInfo.DUTCH_HALVES_KEY,
        RecipeViewerInfo.PET_FLAP_KEY,
        RecipeViewerInfo.PARTS_KEY,
        RecipeViewerInfo.OPENS_ITSELF_KEY,
        RecipeViewerInfo.HEAVY_SWING_KEY,
        RecipeViewerInfo.LOWERS_KEY);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("everyKey")
  @DisplayName("every line a recipe viewer can show resolves through the language file")
  void everyLineResolvesThroughTheLanguageFile(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "the language file has no " + key);
  }

  @Test
  @DisplayName("a door a player can open by hand says so, rather than saying redstone only")
  void aHandOpenedDoorSaysItOpensByHand() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.handOpened());

    assertTrue(
        info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_KEY)),
        "a hand-opened door does not say it opens by hand");
    assertFalse(
        info.lines().contains(Text.translatable(RecipeViewerInfo.REDSTONE_ONLY_KEY)),
        "a hand-opened door claims to be redstone only");
  }

  @Test
  @DisplayName("a door that only answers to redstone says so, rather than inviting a right click")
  void aRedstoneOnlyDoorSaysItOpensToRedstoneOnly() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.redstoneOnly());

    assertTrue(
        info.lines().contains(Text.translatable(RecipeViewerInfo.REDSTONE_ONLY_KEY)),
        "a redstone-only door does not say so");
    assertFalse(
        info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_KEY)),
        "a redstone-only door claims to open by hand");
  }

  @Test
  @DisplayName("a portcullis says it rises and answers to redstone, and never that it swings")
  void aPortcullisSaysItRises() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.portcullis());

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SIZING_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.RISES_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.REDSTONE_ONLY_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.SWING_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.SPLITTING_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.NEEDS_WALL_KEY)));
  }

  @Test
  @DisplayName("a roller shutter opens by hand but never promises that villagers will raise it")
  void aRollerShutterOpensByHandButNotForVillagers() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.rollerShutter());

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.RISES_KEY)));
    assertTrue(
        info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_NOT_VILLAGERS_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_KEY)));
  }

  @Test
  @DisplayName("a curtain says it parts and can be dyed, and opens by hand")
  void aCurtainSaysItPartsAndDyes() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.ofKind(DoorKind.CURTAIN));

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.PARTS_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.DYED_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.NEEDS_WALL_KEY)));
  }

  @Test
  @DisplayName(
      "an automatic door says it opens itself, never that it opens by hand or redstone only")
  void anAutomaticDoorSaysItOpensItself() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.ofKind(DoorKind.AUTOMATIC));

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.PARTS_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_ITSELF_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.REDSTONE_ONLY_KEY)));
  }

  @Test
  @DisplayName("a vault door says it swings slowly, and that villagers never open it")
  void aVaultDoorSaysItSwingsSlowly() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.ofKind(DoorKind.VAULT));

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.HEAVY_SWING_KEY)));
    assertTrue(
        info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_NOT_VILLAGERS_KEY)));
  }

  @Test
  @DisplayName("a drawbridge says it lowers, and that villagers never open it")
  void aDrawbridgeSaysItLowers() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.ofKind(DoorKind.DRAWBRIDGE));

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.LOWERS_KEY)));
    assertTrue(
        info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_NOT_VILLAGERS_KEY)));
    assertFalse(info.lines().contains(Text.translatable(RecipeViewerInfo.SWING_KEY)));
  }

  private static Stream<Arguments> doorsWithTheirOwnLine() {
    return Stream.of(
        Arguments.of(DoorKind.BOOKSHELF, RecipeViewerInfo.FLUSH_KEY),
        Arguments.of(DoorKind.DYED, RecipeViewerInfo.DYED_KEY),
        Arguments.of(DoorKind.DUTCH, RecipeViewerInfo.DUTCH_HALVES_KEY),
        Arguments.of(DoorKind.PET, RecipeViewerInfo.PET_FLAP_KEY));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("doorsWithTheirOwnLine")
  @DisplayName("a door with its own rule fills its doorway and explains the rule")
  void aDoorWithItsOwnRuleExplainsIt(final DoorKind kind, final String key) {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.ofKind(kind));

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SIZING_KEY)));
    assertTrue(info.lines().contains(Text.translatable(key)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.OPENS_BY_HAND_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.ONE_ITEM_KEY)));
  }

  @Test
  @DisplayName("a door that fills its doorway says so, since that is the mod's whole premise")
  void aDoorThatFillsItsDoorwaySaysSo() {
    for (final RecipeViewerInfo info : RecipeViewerInfo.forDoors(TestDoors.multiBlock())) {
      assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SIZING_KEY)));
      assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SPLITTING_KEY)));
      assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SWING_KEY)));
      assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.ONE_ITEM_KEY)));
    }
  }

  @Test
  @DisplayName("a saloon door never claims to fill a doorway, because it deliberately does not")
  void aSaloonDoorNeverClaimsToFillADoorway() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.saloon());

    assertFalse(
        info.lines().contains(Text.translatable(RecipeViewerInfo.SIZING_KEY)),
        "a saloon door claims to fill its doorway");
    assertFalse(
        info.lines().contains(Text.translatable(RecipeViewerInfo.SPLITTING_KEY)),
        "a saloon door claims to split into a double door");
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SHORT_LEAF_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.BOTH_WAYS_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.RETURNS_TO_REST_KEY)));
  }

  @Test
  @DisplayName(
      "a sliding door fills its doorway and says it slides into the wall, not that it swings")
  void aSlidingDoorSaysItSlides() {
    final RecipeViewerInfo info = RecipeViewerInfo.forDoor(TestDoors.sliding());

    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SIZING_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.SLIDES_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.NEEDS_WALL_KEY)));
    assertTrue(info.lines().contains(Text.translatable(RecipeViewerInfo.ONE_ITEM_KEY)));
    assertFalse(
        info.lines().contains(Text.translatable(RecipeViewerInfo.SWING_KEY)),
        "a sliding door claims to swing");
    assertFalse(
        info.lines().contains(Text.translatable(RecipeViewerInfo.SPLITTING_KEY)),
        "a sliding door claims to split into a double door");
  }

  @Test
  @DisplayName("an entry is namespaced to the mod, so a viewer cannot collide it with another mod")
  void anEntryIsNamespacedToTheMod() {
    assertEquals(
        HeistCraft.MOD_ID, RecipeViewerInfo.forDoor(TestDoors.handOpened()).id().getNamespace());
  }

  @Test
  @DisplayName("an entry id starts with a slash, so EMI files it as synthetic rather than missing")
  void anEntryIdIsSynthetic() {
    assertEquals(
        Identifier.of("heistcraft", "/info/spruce_test_door"),
        RecipeViewerInfo.forDoor(TestDoors.handOpened()).id());
  }

  @Test
  @DisplayName("two doors get two distinct entry ids, so neither viewer drops one of them")
  void twoDoorsGetDistinctIds() {
    final List<RecipeViewerInfo> entries = RecipeViewerInfo.forDoors(TestDoors.multiBlock());

    assertNotEquals(entries.get(0).id(), entries.get(1).id());
  }

  @Test
  @DisplayName("one entry is produced per door, so no door is described twice or not at all")
  void oneEntryIsProducedPerDoor() {
    assertEquals(
        TestDoors.multiBlock().size(), RecipeViewerInfo.forDoors(TestDoors.multiBlock()).size());
  }

  @Test
  @DisplayName("an entry that says nothing is rejected rather than shown as a blank panel")
  void anEntryThatSaysNothingIsRejected() {
    final RegisteredDoor door = TestDoors.handOpened();

    assertThrows(
        IllegalArgumentException.class,
        () -> new RecipeViewerInfo(door.name(), door.item(), List.of()));
  }

  @Test
  @DisplayName("an entry with no item is rejected rather than attached to nothing")
  void anEntryWithNoItemIsRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new RecipeViewerInfo("a_door", null, List.of(Text.literal("something"))));
  }

  @Test
  @DisplayName("a door with a rule of its own says so, and a plain door adds nothing")
  void aDoorWithItsOwnRuleSaysSo() {
    assertEquals(
        RecipeViewerInfo.KEY_PREFIX + "no_lock",
        RecipeViewerInfo.styleKeyFor(TestDoors.ofKind(DoorKind.SALOON)).orElseThrow());
    assertTrue(RecipeViewerInfo.styleKeyFor(TestDoors.handOpened()).isEmpty());
  }
}
