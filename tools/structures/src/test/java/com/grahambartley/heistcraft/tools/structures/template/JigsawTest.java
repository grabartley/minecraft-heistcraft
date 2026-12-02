package com.grahambartley.heistcraft.tools.structures.template;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class JigsawTest {

  @Test
  void movedTakesANewPositionAndFinalState() {
    final Jigsaw jigsaw = new Jigsaw(new Pos(0, 0, 0), "up", "a", "b", "pool", "minecraft:air");
    assertEquals(
        new Jigsaw(new Pos(1, 2, 1), "up", "a", "b", "pool", "minecraft:stone"),
        jigsaw.moved(new Pos(1, 2, 1), "minecraft:stone"));
  }
}
