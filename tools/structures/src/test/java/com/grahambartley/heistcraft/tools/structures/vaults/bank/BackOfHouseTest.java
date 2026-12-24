package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BackOfHouseTest {

  @Test
  void laysPlanksOverTheStaffSideOfTheFloor() {
    final Template t = new Template("x", 35, 26, 31);
    final BankPalette p = BankPalette.BIOMES.get("plains");
    t.set(20, 2, 7, p.smooth());
    BackOfHouse.build(t, p, "a");
    assertEquals("minecraft:spruce_planks", t.get(20, 2, 7));
  }

  @Test
  void aStaffDeckSkipsTheShaftAndBeamsEveryFourth() {
    final Template t = new Template("x", 35, 26, 31);
    BackOfHouse.staffDeck(t, 8, "minecraft:oak_planks", "minecraft:oak_log");
    assertEquals("minecraft:oak_log", t.get(5, 8, 5));
    assertEquals("minecraft:oak_planks", t.get(6, 8, 5));
    assertEquals(null, t.get(9, 8, 7));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"a|minecraft:cauldron", "b|minecraft:smoker[facing=south,lit=false]"})
  void theKitchenChangesWithTheVariant(final String variant, final String block) {
    final Template t = new Template("x", 35, 26, 31);
    BackOfHouse.build(t, BankPalette.BIOMES.get("desert"), variant);
    assertEquals(block, t.get(7, 3, 5));
  }

  @Test
  void theKitchenIsWalledOffAndHoldsTheFootlockers() {
    final Template t = new Template("x", 35, 26, 31);
    BackOfHouse.build(t, BankPalette.BIOMES.get("plains"), "a");
    for (int y = 3; y <= 7; y++) {
      assertEquals("minecraft:spruce_planks", t.get(8, y, 5));
    }
    assertEquals("heistcraft:deposit_box[facing=east,kind=locker]", t.get(5, 3, 7));
    assertEquals("heistcraft:deposit_box[facing=east,kind=locker]", t.get(5, 3, 10));
  }
}
