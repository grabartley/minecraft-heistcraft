package com.grahambartley.heistcraft.tools.structures.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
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
  void carveFillsEveryUnsetCellInTheBandWithAir() {
    t.set(1, 2, 1, "stone");
    t.carve(1, 2);
    assertNull(t.get(0, 0, 0));
    assertEquals("minecraft:air", t.get(0, 1, 0));
    assertEquals("minecraft:air", t.get(0, 2, 0));
    assertEquals("minecraft:stone", t.get(1, 2, 1));
    assertNull(t.get(0, 3, 0));
  }

  @Test
  void shellHollowsTheBoxAndLaysFloorAndCeiling() {
    t.shell(0, 0, 0, 4, 4, 4, "stone", "oak_planks", "glass");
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
    assertEquals("heistcraft:a", data.get("name"));
    assertEquals("heistcraft:b", data.get("target"));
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
  void placeAndPlaceIfEmptyWriteRawCells() {
    t.place(new Pos(0, 0, 0), "minecraft:stone");
    t.placeIfEmpty(new Pos(0, 0, 0), "minecraft:dirt");
    t.placeIfEmpty(new Pos(1, 0, 0), "minecraft:dirt");
    assertEquals("minecraft:stone", t.get(0, 0, 0));
    assertEquals("minecraft:dirt", t.get(1, 0, 0));
  }

  @Test
  void clearDataDropsOnlyTheBlockData() {
    t.set(1, 1, 1, "barrel", Nbt.compound("id", "minecraft:barrel"));
    t.clearData(new Pos(1, 1, 1));
    assertNull(t.blockData().get(new Pos(1, 1, 1)));
    assertEquals("minecraft:barrel", t.get(1, 1, 1));
  }

  @Test
  void recordsFixturesJigsawsAndLoreKeys() {
    t.addFixture(Fixture.at("route", new Pos(1, 1, 1)));
    t.addJigsaw(new Jigsaw(new Pos(0, 0, 0), "up", "a", "b", "p", "minecraft:air"));
    t.addLoreKeys(List.of("k1", "k2"));
    assertEquals(1, t.fixtures().size());
    assertEquals(1, t.jigsaws().size());
    assertEquals(List.of("k1", "k2"), List.copyOf(t.loreKeys()));
  }

  @Test
  void embedCopiesAnotherTemplateShifted() {
    final Template inner = new Template("i", 2, 2, 2);
    inner.set(0, 0, 0, "stone", Nbt.compound("id", "x"));
    inner.addFixture(Fixture.at("route", new Pos(1, 1, 1)));
    inner.exempt(0, 1, 0, "ROOM", "why");
    inner.addLoreKeys(List.of("k"));
    inner.entity(0, 0, 0, Nbt.compound());
    t.embed(inner, 1, 2, 3);
    assertEquals("minecraft:stone", t.get(1, 2, 3));
    assertEquals(Nbt.compound("id", "x"), t.blockData().get(new Pos(1, 2, 3)));
    assertEquals(new Pos(2, 3, 4), t.fixtures().get(0).pos());
    assertEquals(new Pos(1, 3, 3), t.exemptions().get(0).pos());
    assertTrue(t.loreKeys().contains("k"));
    assertTrue(t.entities().isEmpty());
  }

  @Test
  void itsCollectionsCannotBeChangedFromOutside() {
    assertThrows(UnsupportedOperationException.class, () -> t.cells().put(new Pos(0, 0, 0), "x"));
    assertThrows(UnsupportedOperationException.class, () -> t.fixtures().add(null));
    assertThrows(UnsupportedOperationException.class, () -> t.loreKeys().add("k"));
    assertThrows(UnsupportedOperationException.class, () -> t.blockData().clear());
  }

  @Test
  void startsWithEmptyProcessorsAndRigidProjection() {
    assertEquals("minecraft:empty", t.processors());
    assertEquals("rigid", t.projection());
    assertFalse(t.loreKeys().iterator().hasNext());
    assertTrue(t.exemptions().isEmpty());
  }
}
