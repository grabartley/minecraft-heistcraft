package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CabinYardTest {

  private static Template yard() {
    final Template t = new Template("test", 25, 14, 22);
    CabinYard.build(t, WaystationPalette.BIOMES.get("plains"), 25);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "0, 0, 2, minecraft:dirt_path",
    "24, 0, 3, minecraft:dirt_path",
    "4, 0, 4, minecraft:coarse_dirt",
    "20, 0, 5, minecraft:coarse_dirt",
    "5, 3, 1, 'minecraft:lantern[hanging=false]'",
    "2, 4, 8, 'minecraft:bell[attachment=ceiling,facing=east]'",
    "2, 2, 6, 'heistcraft:vault_bell_pull[cut=false,facing=north]'",
    "2, 4, 6, 'heistcraft:vault_bell_rope[facing=north]'",
    "2, 5, 6, 'minecraft:chain[axis=z]'",
    "4, 1, 8, 'minecraft:hay_block[axis=x]'",
    "4, 1, 9, minecraft:barrel"
  })
  void laysTheRoadsideAndBelfry(final int x, final int y, final int z, final String state) {
    assertEquals(state, yard().get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({"bell, 2, 4, 8", "bell_pull, 2, 2, 6"})
  void registersBellFixtures(final String kind, final int x, final int y, final int z) {
    assertTrue(yard().fixtures().contains(Fixture.at(kind, new Pos(x, y, z))));
  }
}
