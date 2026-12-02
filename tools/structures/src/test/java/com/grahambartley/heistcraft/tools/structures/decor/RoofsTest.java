package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoofsTest {

  @Test
  void aTreadIsExemptFromEveryStairRule() {
    final Template t = new Template("x", 1, 1, 1);
    Roofs.tread(t, 0, 0, 0, "south", "oak_stairs");
    assertEquals("minecraft:oak_stairs[facing=south,half=bottom,shape=straight]", t.get(0, 0, 0));
    assertEquals(
        List.of("STAIR_RISE", "STAIR_DEAD_END", "STAIR_HEADROOM"),
        t.exemptions().stream().map(e -> e.rule()).toList());
    t.exemptions().forEach(e -> assertEquals(new Pos(0, 0, 0), e.pos()));
  }

  @Test
  void anOddGableXRisesToASlabRidge() {
    final Template t = new Template("x", 5, 5, 5);
    final int top =
        Roofs.gableX(t, 1, 3, 0, 4, 0, "oak_stairs", "oak_slab", "minecraft:oak_planks", null, 1);
    assertEquals(2, top);
    assertEquals("minecraft:oak_stairs[facing=south,half=bottom,shape=straight]", t.get(0, 0, 0));
    assertEquals("minecraft:oak_stairs[facing=north,half=bottom,shape=straight]", t.get(4, 0, 4));
    assertEquals("minecraft:oak_planks", t.get(1, 0, 2));
    assertEquals("minecraft:air", t.get(2, 0, 2));
    assertEquals("minecraft:oak_slab[type=bottom]", t.get(2, 2, 2));
  }

  @Test
  void anEvenGableZEndsWithoutASlab() {
    final Template t = new Template("x", 4, 4, 4);
    final int top =
        Roofs.gableZ(
            t,
            0,
            3,
            1,
            2,
            0,
            "oak_stairs",
            "oak_slab",
            "minecraft:oak_planks",
            "minecraft:stone",
            0);
    assertEquals(2, top);
    assertEquals("minecraft:oak_stairs[facing=east,half=bottom,shape=straight]", t.get(0, 0, 1));
    assertEquals("minecraft:oak_stairs[facing=west,half=bottom,shape=straight]", t.get(3, 0, 2));
    assertEquals("minecraft:stone", t.get(1, 0, 1));
    assertEquals(null, t.get(1, 2, 1));
  }
}
