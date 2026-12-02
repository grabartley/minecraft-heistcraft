package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.LinkedHashMap;
import org.junit.jupiter.api.Test;

class PlinthTest {

  private final CustomsPalette p = CustomsPalette.GROUPS.get("temperate");

  @Test
  void liftsEverythingByThePlinthHeight() {
    final Template hall = new Template("h", 31, 22, 21);
    VaultFixtures.marker(hall, 5, 3, 5, "route");
    hall.exempt(1, 1, 1, "ROOM", "r");
    hall.entity(2, 3, 4, new LinkedHashMap<>());
    hall.jigsaw(15, 2, 0, "north", "a", "b");
    final Template n = Plinth.raise(hall, p);
    assertEquals(new Pos(5, 3 + Stairwell.PLINTH, 5), n.fixtures().get(0).pos());
    assertEquals(new Pos(1, 15, 1), n.exemptions().get(0).pos());
    assertEquals(new Pos(15, 16, 0), n.jigsaws().get(0).pos());
    assertEquals(1, n.entities().size());
  }

  @Test
  void fillsTheBaseAndStepsDownToLowTide() {
    final Template n = Plinth.raise(new Template("h", 31, 22, 21), p);
    assertEquals("minecraft:stone_bricks", n.get(5, 5, 5));
    assertEquals("minecraft:stone_brick_stairs[facing=north,half=bottom]", n.get(13, 14, 21));
  }

  @Test
  void splicesTheStairShaftIntoThePlinthInTheBaseStone() {
    final Template n =
        Plinth.raise(new Template("h", 31, 22, 21), CustomsPalette.GROUPS.get("cold"));
    assertEquals("minecraft:deepslate_bricks", n.get(19, 0, 6));
    assertEquals("minecraft:smooth_stone", n.get(25, 13, 7));
    assertEquals("customs_stairs", n.jigsaws().get(n.jigsaws().size() - 1).name());
  }
}
