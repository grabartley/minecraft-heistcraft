package com.grahambartley.heistcraft.tools.structures.vaults.hideout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HideoutsTest {

  @TempDir Path root;

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "plains|minecraft:oak_door|1|0|minecraft:oak_stairs[facing=south,half=bottom,shape=straight]",
        "desert|minecraft:jungle_door|2|1|minecraft:smooth_sandstone_slab[type=bottom]"
      })
  void eachBiomeUsesItsPalette(
      final String biome, final String door, final int x, final int z, final String roof) {
    final Template t = Hideouts.build(biome, Hideouts.BIOMES.get(biome));
    assertEquals("village/" + biome + "/hideout", t.path());
    assertTrue(t.get(1, Hideouts.FLOOR + 1, 4).startsWith(door + "["));
    assertEquals(roof, t.get(x, Hideouts.FLOOR + 4, z));
  }

  @Test
  void theDenHidesBelowAndJoinsTheVillageStreet() {
    final Template t = Hideouts.build("taiga", Hideouts.BIOMES.get("taiga"));
    assertEquals("minecraft:lectern[facing=west,has_book=true,powered=false]", t.get(7, 1, 6));
    assertEquals("minecraft:dark_oak_slab[type=top]", t.get(5, 3, 1));
    assertEquals("minecraft:dark_oak_slab[type=top]", t.get(7, 3, 7));
    assertEquals("minecraft:bookshelf", t.get(5, 4, 1));
    assertEquals(
        "minecraft:spruce_fence_gate[facing=east,in_wall=false,open=false,powered=false]",
        t.get(3, 1, 7));
    assertEquals("minecraft:jigsaw[orientation=west_up]", t.get(0, Hideouts.FLOOR, 4));
    assertEquals(
        "minecraft:building_entrance",
        t.blockData().get(new Pos(0, Hideouts.FLOOR, 4)).get("name"));
    assertTrue(t.get(2, Hideouts.FLOOR, 1).startsWith("minecraft:spruce_trapdoor["));
  }

  @Test
  void writesFiveHideoutsAndCollectsTheirLoreKeys() {
    final OutputTree out = new OutputTree(root);
    final Set<String> lore = new LinkedHashSet<>();
    Hideouts.write(out, lore);
    assertEquals(5, out.written().size());
    assertTrue(lore.contains("book.heistcraft.lore.hideout.informant.title"));
  }
}
