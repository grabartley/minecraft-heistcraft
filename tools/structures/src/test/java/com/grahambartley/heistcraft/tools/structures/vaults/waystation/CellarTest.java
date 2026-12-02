package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CellarTest {

  @ParameterizedTest
  @CsvSource({
    "a, 1, 2, 6, minecraft:barrel",
    "a, 10, 3, 9, 'heistcraft:coin_tray[facing=north]'",
    "b, 1, 3, 6, minecraft:bookshelf",
    "b, 3, 3, 6, 'heistcraft:coin_tray[facing=east]'",
    "a, 3, 7, 10, 'minecraft:stone_brick_stairs[facing=west,half=bottom,shape=straight]'",
    "b, 8, 2, 11, 'minecraft:stone_brick_stairs[facing=west,half=bottom,shape=straight]'",
    "a, 5, 1, 10, minecraft:stone_bricks",
    "b, 7, 2, 2, 'minecraft:lectern[facing=south,has_book=true,powered=false]'",
    "a, 11, 5, 7, heistcraft:vault_lamp",
    "a, 14, 3, 6, minecraft:air"
  })
  void furnishesEachCellar(
      final String variant, final int x, final int y, final int z, final String state) {
    final Template t = Cellar.build(variant);
    assertEquals("vault/waystation/cellar_" + variant, t.path());
    assertEquals(state, t.get(x, y, z));
  }

  @Test
  @SuppressWarnings("unchecked")
  void lecternHoldsTheTollLedger() {
    final Map<String, Object> data = Cellar.build("a").blockData().get(new Pos(7, 2, 2));
    final Map<String, Object> book = (Map<String, Object>) data.get("Book");
    assertEquals("minecraft:written_book", book.get("id"));
    assertEquals(Cellar.LEDGER, book);
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void linksUpToTheCabinAndOnToTheVaultStair(final String variant) {
    final Template t = Cellar.build(variant);
    assertEquals(
        List.of(
            new Jigsaw(
                new Pos(8, 7, 10),
                "up",
                "waystation_cellar_top",
                "waystation_stairs",
                "minecraft:empty",
                "minecraft:stone"),
            new Jigsaw(
                new Pos(14, 1, 5),
                "east",
                "waystation_stair_door",
                "waystation_stair_top",
                "heistcraft:vault/waystation/vault_stair",
                "minecraft:stone_bricks")),
        t.jigsaws());
    assertTrue(t.fixtures().contains(Fixture.at("way_out", new Pos(12, 2, 6))));
    assertTrue(t.fixtures().contains(Fixture.at("lamp", new Pos(11, 5, 7))));
  }
}
