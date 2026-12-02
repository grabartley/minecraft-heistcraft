package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TributeHallTest {

  private static Template hall(final String variant) {
    final Template t = new Template("test", GatehouseGrid.W, GatehouseGrid.H, GatehouseGrid.D);
    TributeHall.build(t, GatehouseGrid.DECK, variant);
    return t;
  }

  @Test
  void rotatesTheWaresFromTheGivenIndex() {
    assertEquals(
        List.of("ledger_stack", "coin_tray", "decorated_pot", "coin_tray", "barrel"),
        TributeHall.rotated(2));
  }

  @ParameterizedTest
  @CsvSource({"a, 15", "b, 21"})
  void theVariantMovesTheBarrel(final String variant, final int x) {
    assertEquals("minecraft:barrel", hall(variant).get(x, 15, 27));
  }

  @Test
  void shelvesTheTributeRoll() {
    assertEquals(
        List.of(
            "book.heistcraft.lore.treasury.tribute.page1",
            "book.heistcraft.lore.treasury.tribute.page2",
            "book.heistcraft.lore.treasury.tribute.title"),
        List.copyOf(hall("a").loreKeys()));
  }
}
