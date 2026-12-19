package com.grahambartley.heistcraft.tools.structures.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Exemption;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.Test;

class JacketTest {

  @Test
  void wrapsTheTemplateInAOneBlockShell() {
    final Template inner = new Template("vault/x/room", 3, 3, 3);
    inner.set(1, 1, 1, "gold_block");
    inner.processors("p");
    inner.exempt(0, 0, 0, "ROOM", "why");
    inner.addLoreKeys(List.of("k"));
    final Template outer = Jacket.wrap(inner, "stone");
    assertEquals(List.of(5, 5, 5), List.of(outer.sizeX(), outer.sizeY(), outer.sizeZ()));
    assertEquals("minecraft:gold_block", outer.get(2, 2, 2));
    assertEquals("minecraft:stone", outer.get(0, 2, 2));
    assertEquals("minecraft:stone", outer.get(4, 4, 4));
    assertEquals("p", outer.processors());
    assertEquals(List.of(new Exemption(new Pos(1, 1, 1), "ROOM", "why")), outer.exemptions());
    assertTrue(outer.loreKeys().contains("k"));
  }

  @Test
  void opensTheShellInFrontOfADoorSeed() {
    final Template inner = new Template("r", 3, 3, 3);
    VaultFixtures.seed(inner, 0, 0, 1, "east", "iron", 1, 2);
    final Template outer = Jacket.wrap(inner, "stone");
    assertEquals("minecraft:air", outer.get(0, 1, 2));
    assertEquals("minecraft:air", outer.get(0, 2, 2));
    assertEquals("minecraft:stone", outer.get(0, 3, 2));
  }

  @Test
  void opensAWayThroughTheShellWithNoDoor() {
    final Template outer = Jacket.wrap(new Template("r", 3, 3, 3), "stone");
    Jacket.openWay(outer, new Pos(0, 0, 1), "east", 2, 2);
    assertEquals("minecraft:air", outer.get(0, 1, 2));
    assertEquals("minecraft:air", outer.get(0, 2, 3));
    assertEquals("minecraft:stone", outer.get(0, 3, 2));
    assertEquals("minecraft:stone", outer.get(0, 1, 4));
  }

  @Test
  void pushesEachJigsawOutIntoTheShell() {
    final Template inner = new Template("r", 3, 3, 3);
    inner.jigsaw(0, 1, 1, "west", "a", "b", "pool", "minecraft:glass", "aligned", "north", 0);
    final Template outer = Jacket.wrap(inner, (x, y, z) -> "minecraft:shell_" + x);
    assertEquals("minecraft:jigsaw[orientation=west_up]", outer.get(0, 2, 2));
    assertEquals("minecraft:glass", outer.get(1, 2, 2));
    assertFalse(outer.blockData().containsKey(new Pos(1, 2, 2)));
    assertEquals("heistcraft:a", outer.blockData().get(new Pos(0, 2, 2)).get("name"));
    assertEquals(
        List.of(new Jigsaw(new Pos(0, 2, 2), "west", "a", "b", "pool", "minecraft:shell_0")),
        outer.jigsaws());
  }

  @Test
  void leavesEntitiesBehind() {
    final Template inner = new Template("r", 1, 1, 1);
    inner.entity(0, 0, 0, new LinkedHashMap<>());
    assertTrue(Jacket.wrap(inner, "stone").entities().isEmpty());
  }
}
