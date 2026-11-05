package com.grahambartley.moredoors.tools.structures.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.tools.structures.nbt.Nbt;
import com.grahambartley.moredoors.tools.structures.nbt.NbtList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TemplateTest {

  private final Template t = new Template("vault/test/piece", 6, 6, 6);

  @ParameterizedTest
  @CsvSource({
    "0, 0, 0, true",
    "5, 5, 5, true",
    "6, 0, 0, false",
    "0, -1, 0, false",
    "0, 0, 6, false"
  })
  void knowsWhatIsInside(final int x, final int y, final int z, final boolean inside) {
    assertEquals(inside, t.inside(x, y, z));
  }

  @Test
  void resizeChangesWhatIsInside() {
    t.resize(6, 6, 8);
    assertTrue(t.inside(0, 0, 7));
    assertEquals(8, t.sizeZ());
  }

  @Test
  void setRefusesACellOutsideTheTemplate() {
    assertThrows(IllegalArgumentException.class, () -> t.set(6, 0, 0, "stone"));
  }

  @Test
  void setAddsTheNamespaceAndKeepsBlockData() {
    t.set(1, 1, 1, "barrel", Nbt.compound("id", "minecraft:barrel"));
    assertEquals("minecraft:barrel", t.get(1, 1, 1));
    assertEquals(Nbt.compound("id", "minecraft:barrel"), t.blockData().get(new Pos(1, 1, 1)));
  }

  @Test
  void settingWithoutDataOrWithEmptyDataDropsOldData() {
    t.set(1, 1, 1, "barrel", Nbt.compound("id", "minecraft:barrel"));
    t.set(1, 1, 1, "barrel", Nbt.compound());
    assertNull(t.blockData().get(new Pos(1, 1, 1)));
  }

  @Test
  void fillCoversTheBoxWhicheverWayRoundItsCornersAre() {
    t.fill(2, 0, 2, 0, 1, 0, "stone");
    assertEquals(18, t.cells().size());
    assertEquals("minecraft:stone", t.get(0, 1, 2));
  }

  @Test
  void replaceOnlyChangesMatchingCells() {
    t.set(0, 0, 0, "stone");
    t.set(1, 0, 0, "dirt");
    t.replace(0, 0, 0, 1, 0, 0, "minecraft:stone", "minecraft:gold_block");
    assertEquals("minecraft:gold_block", t.get(0, 0, 0));
    assertEquals("minecraft:dirt", t.get(1, 0, 0));
  }

  @Test
  void clearFromFillsUnsetCellsAboveTheTallestBlockWithAir() {
    t.set(0, 2, 0, "stone");
    t.clearFrom(1);
    assertNull(t.get(0, 1, 0));
    assertEquals("minecraft:stone", t.get(0, 2, 0));
    assertEquals("minecraft:air", t.get(0, 3, 0));
    assertEquals("minecraft:air", t.get(1, 1, 0));
  }

  @Test
  void clearFromKeepsCellsAlreadySet() {
    t.set(0, 4, 0, "glass");
    t.set(0, 2, 0, "stone");
    t.clearFrom(0);
    assertEquals("minecraft:glass", t.get(0, 4, 0));
    assertEquals("minecraft:air", t.get(0, 5, 0));
  }

  @Test
  void shellHollowsTheBoxAndLaysFloorAndCeiling() {
    t.shell(0, 0, 0, 4, 4, 4, "stone", "oak_planks", "glass", true);
    assertEquals("minecraft:stone", t.get(0, 2, 2));
    assertEquals("minecraft:air", t.get(2, 2, 2));
    assertEquals("minecraft:oak_planks", t.get(2, 0, 2));
    assertEquals("minecraft:glass", t.get(2, 4, 2));
    assertEquals("minecraft:stone", t.get(0, 0, 0));
  }

  @Test
  void jigsawWritesItsBlockDataAndRemembersItself() {
    t.jigsaw(1, 0, 1, "down", "a", "b");
    assertEquals("minecraft:jigsaw[orientation=down_north]", t.get(1, 0, 1));
    final Map<String, Object> data = t.blockData().get(new Pos(1, 0, 1));
    assertEquals(
        List.of(
            "id",
            "name",
            "target",
            "pool",
            "joint",
            "final_state",
            "placement_priority",
            "selection_priority"),
        List.copyOf(data.keySet()));
    assertEquals("more-doors:a", data.get("name"));
    assertEquals("more-doors:b", data.get("target"));
    assertEquals(
        List.of(new Jigsaw(new Pos(1, 0, 1), "down", "a", "b", "minecraft:empty", "minecraft:air")),
        t.jigsaws());
  }

  @Test
  void aSidewaysJigsawPointsUp() {
    t.jigsaw(0, 0, 0, "east", "a", "b", "p", "minecraft:stone", "rollable", "north", 2);
    assertEquals("minecraft:jigsaw[orientation=east_up]", t.get(0, 0, 0));
    assertEquals(2, t.blockData().get(new Pos(0, 0, 0)).get("selection_priority"));
  }

  @Test
  void entitySitsInTheMiddleOfItsBlock() {
    t.entity(1, 2, 3, Nbt.compound("id", "minecraft:minecart"));
    final Map<String, Object> entity = t.entities().get(0);
    assertEquals(NbtList.doubles(1.5, 2, 3.5), entity.get("pos"));
    assertEquals(NbtList.ints(1, 2, 3), entity.get("blockPos"));
  }

  @Test
  void fixturePlacersSetTheirBlockAndRecordAFixture() {
    t.marker(0, 0, 0, "entrance");
    t.seed(1, 0, 0, "east", "iron", 2, 3);
    t.sideDoor(2, 0, 0, "north");
    t.box(3, 0, 0, "south", "bonus");
    t.bell(4, 0, 0);
    t.shutter(5, 0, 0, "west");
    assertEquals(
        List.of("entrance", "door_seed", "side_door", "box_bonus", "bell", "shutter"),
        t.fixtures().stream().map(Fixture::kind).toList());
    assertEquals(
        "more-doors:sealed_door_seed[facing=east,height=3,metal=iron,width=2]", t.get(1, 0, 0));
    assertEquals("minecraft:bell[attachment=ceiling,facing=north]", t.get(4, 0, 0));
  }

  @Test
  void onlyAHighLampIsExemptFromReach() {
    t.lamp(0, 0, 0);
    t.lamp(1, 0, 0, true);
    assertEquals(
        List.of(new Exemption(new Pos(1, 0, 0), "REACH", Template.HIGH_LAMP_REASON)),
        t.exemptions());
  }

  @Test
  void decorFacesNorthUnlessTold() {
    t.decor(0, 0, 0, "coin_tray");
    assertEquals("more-doors:coin_tray[facing=north]", t.get(0, 0, 0));
  }

  @Test
  void bellPullRunsRopeUpAndChainAcrossToTheBell() {
    t.bellPull(new Pos(3, 4, 1), 1, 1, 1, "east");
    assertEquals("more-doors:vault_bell_pull[cut=false,facing=east]", t.get(1, 1, 1));
    for (int y = 2; y < 5; y++) {
      assertEquals("more-doors:vault_bell_rope[facing=east]", t.get(1, y, 1));
    }
    assertEquals("minecraft:chain[axis=x]", t.get(1, 5, 1));
    assertEquals("minecraft:chain[axis=x]", t.get(2, 5, 1));
    assertNull(t.get(3, 5, 1));
  }

  @Test
  void bellPullRunsChainAlongZBackwards() {
    t.bellPull(new Pos(1, 1, 0), 1, 0, 3, "north", 2);
    assertEquals("minecraft:chain[axis=z]", t.get(1, 2, 3));
    assertEquals("minecraft:chain[axis=z]", t.get(1, 2, 1));
    assertNull(t.get(1, 2, 0));
  }

  @Test
  void startsWithEmptyProcessorsAndRigidProjection() {
    assertEquals("minecraft:empty", t.processors());
    assertEquals("rigid", t.projection());
    assertFalse(t.loreKeys().iterator().hasNext());
    assertTrue(t.exemptions().isEmpty());
  }
}
