package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CabinRoomsTest {

  private static Template room() {
    return new Template("test", 25, 14, 22);
  }

  @ParameterizedTest
  @CsvSource({
    "15, 3, 10, 'heistcraft:coin_tray[facing=west]'",
    "19, 4, 9, 'heistcraft:key_rack[facing=south]'",
    "14, 3, 9, 'minecraft:spruce_wall_sign[facing=west,waterlogged=false]'",
    "18, 2, 9, 'minecraft:lectern[facing=south,has_book=true,powered=false]'",
    "16, 2, 10, 'minecraft:spruce_slab[type=bottom]'"
  })
  void furnishesTheClerksCorner(final int x, final int y, final int z, final String state) {
    final Template t = room();
    CabinRooms.clerksCorner(t, WaystationPalette.BIOMES.get("taiga"));
    assertEquals(state, t.get(x, y, z));
  }

  @Test
  void clerksCornerRecordsItsLoreKeys() {
    final Template t = room();
    CabinRooms.clerksCorner(t, WaystationPalette.BIOMES.get("plains"));
    assertTrue(t.loreKeys().contains("sign.heistcraft.notice.waystation.tolls.line3"));
    assertTrue(t.loreKeys().contains("sign.heistcraft.notice.waystation.duty_night.line4"));
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.waystation.clerk.title"));
    assertTrue(t.blockData().containsKey(new Pos(18, 2, 9)));
  }

  @ParameterizedTest
  @CsvSource({"a, minecraft:cake[bites=3]", "b, minecraft:cake[bites=5]"})
  void guardsTableCakeDependsOnTheVariant(final String variant, final String cake) {
    final Template t = room();
    CabinRooms.guardsTable(t, WaystationPalette.BIOMES.get("plains"), variant);
    assertEquals(cake, t.get(13, 3, 14));
    assertEquals("minecraft:oak_slab[type=top]", t.get(12, 2, 14));
  }

  @ParameterizedTest
  @CsvSource({
    "7, 4, 15,"
        + " 'minecraft:iron_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=false]'",
    "7, 4, 16,"
        + " 'minecraft:iron_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=false]'",
    "7, 5, 15, 'minecraft:chain[axis=y]'"
  })
  void hangsTheCellarHatchOpen(final int x, final int y, final int z, final String state) {
    final Template t = room();
    CabinRooms.cellarHatch(t);
    assertEquals(state, t.get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({
    "17, 2, 14, 'minecraft:red_bed[facing=east,occupied=false,part=foot]'",
    "18, 2, 16, 'minecraft:red_bed[facing=east,occupied=false,part=head]'",
    "19, 6, 16, 'minecraft:lantern[hanging=true]'",
    "19, 2, 16, 'heistcraft:deposit_box[facing=west,kind=locker]'",
    "19, 2, 14, 'minecraft:lectern[facing=west,has_book=true,powered=false]'"
  })
  void makesUpTheGuardBunks(final int x, final int y, final int z, final String state) {
    final Template t = room();
    CabinRooms.guardBunks(t);
    assertEquals(state, t.get(x, y, z));
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.waystation.letter.page2"));
  }
}
