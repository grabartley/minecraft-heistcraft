package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RoadTest {

  @ParameterizedTest
  @CsvSource({
    "a, 3, 0, minecraft:dirt_path",
    "a, 5, 1, minecraft:dirt_path",
    "b, 3, 0, minecraft:coarse_dirt",
    "b, 5, 1, minecraft:gravel",
    "b, 11, 1, minecraft:gravel",
    "b, 7, 0, minecraft:dirt_path"
  })
  void pavesStraightRoads(final String variant, final int x, final int z, final String state) {
    final Template t = Road.straight(variant);
    assertEquals("vault/waystation/road_" + variant, t.path());
    assertEquals(16, t.sizeX());
    assertEquals(state, t.get(x, 0, z));
  }

  @Test
  void straightRoadsLinkBothEndsBackIntoThePool() {
    assertEquals(
        List.of(
            new Jigsaw(
                new Pos(0, 0, 0), "west", Road.CONNECTOR, Road.CONNECTOR, Road.POOL, Road.PATH),
            new Jigsaw(
                new Pos(15, 0, 0), "east", Road.CONNECTOR, Road.CONNECTOR, Road.POOL, Road.PATH)),
        Road.straight("a").jigsaws());
  }

  @ParameterizedTest
  @CsvSource({
    "3, 1, minecraft:dirt_path",
    "4, 0, minecraft:coarse_dirt",
    "4, 1, minecraft:coarse_dirt",
    "5, 1, minecraft:coarse_dirt",
    "6, 0, minecraft:coarse_dirt"
  })
  void roadEndFrays(final int x, final int z, final String state) {
    assertEquals(state, Road.end().get(x, 0, z));
  }

  @Test
  void roadEndLeavesGapsAndClosesThePool() {
    final Template t = Road.end();
    assertEquals(8, t.sizeX());
    assertNull(t.get(5, 0, 0));
    assertNull(t.get(7, 0, 0));
    assertEquals("minecraft:empty", t.jigsaws().get(0).pool());
    assertEquals(1, t.jigsaws().size());
  }
}
