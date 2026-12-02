package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HallShellTest {

  private final Template t = new Template("x", 31, 22, 21);

  @ParameterizedTest
  @CsvSource({"a, minecraft:bricks", "b, minecraft:oak_planks"})
  void wallsChangeWithTheVariant(final String variant, final String wall) {
    HallShell.walls(t, CustomsPalette.GROUPS.get("temperate"), variant);
    assertEquals(wall, t.get(4, 4, 3));
  }

  @Test
  void theFrontDoorsAreExemptFromSharingASpace() {
    HallShell.frontDoors(t, CustomsPalette.GROUPS.get("cold"));
    assertEquals(2, t.exemptions().size());
    assertTrue(t.get(15, 3, HallShell.Z1).startsWith("minecraft:spruce_door["));
  }

  @Test
  void thePierSideIsAWallOfShutters() {
    HallShell.pierShutters(t, CustomsPalette.GROUPS.get("cold"));
    assertEquals(20, t.fixtures().size());
  }
}
