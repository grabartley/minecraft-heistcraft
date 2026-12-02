package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AuditHallTest {

  private static Template hall(final String variant) {
    final Template t = new Template("test", GatehouseGrid.W, GatehouseGrid.H, GatehouseGrid.D);
    t.air(
        0,
        GatehouseGrid.DECK + 1,
        0,
        GatehouseGrid.W - 1,
        GatehouseGrid.DECK + 1,
        GatehouseGrid.D - 1);
    AuditHall.build(t, GatehouseGrid.DECK, GatehouseGrid.ROOF, variant);
    return t;
  }

  @ParameterizedTest
  @CsvSource({"a, 11, 23", "b, 23, 11"})
  void theVariantSwapsWhichChainOfOfficeHangsLower(
      final String variant, final int lower, final int higher) {
    final Template t = hall(variant);
    assertEquals("minecraft:gilded_blackstone", t.get(lower, 22, 17));
    assertEquals("minecraft:gilded_blackstone", t.get(higher, 24, 17));
    assertEquals("minecraft:chain[axis=y]", t.get(lower, 23, 17));
  }

  @Test
  void laysACarpetDownTheAisle() {
    assertEquals("minecraft:black_carpet", hall("a").get(14, 15, 17));
  }

  @Test
  void shelvesTwoLoreBooks() {
    assertEquals(
        List.of(
            "book.heistcraft.lore.treasury.hall.page1",
            "book.heistcraft.lore.treasury.hall.page2",
            "book.heistcraft.lore.treasury.hall.title",
            "book.heistcraft.lore.treasury.throne.page1",
            "book.heistcraft.lore.treasury.throne.page2",
            "book.heistcraft.lore.treasury.throne.title"),
        List.copyOf(hall("a").loreKeys()));
  }

  @Test
  void hangsLanternsEitherSideOfTheChainOfOffice() {
    final Template t = new Template("test", 5, 10, 3);
    AuditHall.chainOfOffice(t, 2, 1, 4, 8);
    assertEquals("minecraft:polished_blackstone_wall", t.get(1, 4, 1));
    assertEquals("minecraft:soul_lantern[hanging=true]", t.get(3, 3, 1));
    assertEquals("minecraft:chain[axis=y]", t.get(2, 7, 1));
    assertNull(t.get(2, 8, 1));
  }

  @ParameterizedTest
  @CsvSource({
    "2, 2, heistcraft:ledger_stack[facing=south]",
    "3, 2, ",
    "4, 2, heistcraft:ledger_stack[facing=south]",
    "2, 1, 'minecraft:polished_blackstone_stairs[facing=south,half=bottom]'",
    "4, 1, ",
    "5, 1, 'minecraft:polished_blackstone_stairs[facing=south,half=bottom]'",
    "6, 1, 'minecraft:polished_blackstone_stairs[facing=south,half=bottom]'"
  })
  void desksSkipEmptyWaresAndStaggerTheirStools(final int x, final int y, final String state) {
    final Template t = new Template("test", 10, 5, 10);
    AuditHall.desk(t, 2, 6, 1, 3, 4, "ledger_stack", null);
    assertEquals(state, t.get(x, y, y == 2 ? 3 : 4));
  }
}
