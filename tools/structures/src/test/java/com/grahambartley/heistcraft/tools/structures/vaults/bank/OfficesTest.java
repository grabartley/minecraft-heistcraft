package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OfficesTest {

  @Test
  void eachOfficeKeepsItsLoreBook() {
    final Template t = new Template("x", 35, 26, 31);
    final BankPalette p = BankPalette.BIOMES.get("plains");
    t.air(14, 9, 5, 19, 12, 13);
    Offices.countingRoom(t, p, "a");
    Offices.managersOffice(t, p, "a");
    Offices.recordsRoom(t);
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.bank.manager.title"));
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.bank.register.title"));
    assertEquals("minecraft:green_carpet", t.get(15, 9, 8));
  }

  @ParameterizedTest
  @CsvSource({"a, west", "b, north"})
  void turnsTheCountingChairByVariant(final String variant, final String facing) {
    final Template t = new Template("x", 35, 26, 31);
    Offices.countingRoom(t, BankPalette.BIOMES.get("plains"), variant);
    assertEquals("minecraft:spruce_stairs[facing=" + facing + ",half=bottom]", t.get(25, 9, 11));
  }
}
