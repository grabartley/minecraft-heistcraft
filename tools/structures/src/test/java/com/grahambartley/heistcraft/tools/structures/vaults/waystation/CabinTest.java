package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Exemption;
import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CabinTest {

  @ParameterizedTest
  @CsvSource({"plains, a", "taiga, b", "meadow, a"})
  void namesAndSizesEachCabin(final String biome, final String variant) {
    final Template t = Cabin.build(biome, variant);
    assertEquals("vault/waystation/" + biome + "/cabin_" + variant, t.path());
    assertEquals(List.of(25, 14, 22), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
  }

  @ParameterizedTest
  @CsvSource({
    "12, 2, 8,"
        + " 'minecraft:oak_door[facing=south,half=lower,hinge=right,open=false,powered=false]'",
    "13, 3, 8,"
        + " 'minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]'",
    "20, 2, 12, 'minecraft:campfire[facing=west,lit=true,signal_fire=false]'",
    "12, 5, 7, 'minecraft:black_wall_banner[facing=north]'",
    "13, 6, 11, minecraft:oak_planks",
    "7, 1, 14, 'minecraft:oak_stairs[facing=west,half=bottom,shape=straight]'",
    "13, 2, 7, 'heistcraft:vault_marker[kind=entrance]'"
  })
  void placesKeyFixturesInThePlainsCabin(
      final int x, final int y, final int z, final String state) {
    assertEquals(state, Cabin.build("plains", "a").get(x, y, z));
  }

  @Test
  void onlyVariantAHasTheBarracksLoft() {
    assertEquals("minecraft:oak_planks", Cabin.build("plains", "a").get(18, 6, 13));
    assertEquals("minecraft:air", Cabin.build("plains", "b").get(18, 6, 13));
  }

  @Test
  void variantBExemptsItsRoofEnds() {
    final List<Exemption> exemptions = Cabin.build("taiga", "b").exemptions();
    assertTrue(exemptions.contains(new Exemption(new Pos(13, 13, 7), "OVERHANG", Cabin.OVERHANG)));
    assertTrue(exemptions.contains(new Exemption(new Pos(13, 13, 18), "OVERHANG", Cabin.OVERHANG)));
    assertTrue(exemptions.contains(new Exemption(new Pos(12, 7, 9), "ROOM", Cabin.ROOF_VOID)));
  }

  @Test
  void connectsToTheCellarAndBothRoadEnds() {
    final List<Jigsaw> jigsaws = Cabin.build("meadow", "a").jigsaws();
    assertEquals(
        List.of(
            new Jigsaw(
                new Pos(14, 0, 15),
                "down",
                "waystation_stairs",
                "waystation_cellar_top",
                "heistcraft:vault/waystation/cellar",
                "minecraft:stone_bricks"),
            new Jigsaw(
                new Pos(0, 0, 2),
                "west",
                "waystation_road",
                "waystation_road",
                Road.POOL,
                "minecraft:dirt_path"),
            new Jigsaw(
                new Pos(24, 0, 2),
                "east",
                "waystation_road",
                "waystation_road",
                Road.POOL,
                "minecraft:dirt_path")),
        jigsaws);
  }

  @ParameterizedTest
  @CsvSource({
    "turnkey_post, 14, 2, 9",
    "turnkey_post, 10, 2, 10",
    "bellringer_post, 4, 1, 8",
    "barracks, 18, 2, 15",
    "route, 13, 1, 19",
    "entrance, 13, 2, 7"
  })
  void marksGuardPostsAndRoutes(final String kind, final int x, final int y, final int z) {
    final List<Fixture> fixtures = Cabin.build("plains", "b").fixtures();
    assertTrue(fixtures.contains(Fixture.at(kind, new Pos(x, y, z))));
  }

  @ParameterizedTest
  @CsvSource({"a", "b"})
  void theBunkRoomHasItsOwnCeiling(final String variant) {
    final Template t = Cabin.build("plains", variant);
    for (int x = 17; x <= 19; x++) {
      for (int z = 14; z <= 16; z++) {
        assertEquals("minecraft:oak_planks", t.get(x, 6, z));
      }
    }
  }
}
