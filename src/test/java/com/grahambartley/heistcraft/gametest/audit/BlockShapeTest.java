package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BlockShapeTest {

  @Test
  void readsBoxes() {
    final BlockShape shape = BlockShape.ofBoxes(1, 2, 3, 4, 5, 6, 0, 0, 0, 16, 9, 16);
    assertEquals(2, shape.boxes());
    assertEquals(4.0, shape.maxX(0));
    assertEquals(9.0, shape.top());
    assertFalse(shape.isFull());
  }

  @Test
  void aFullCubeIsFull() {
    assertTrue(BlockShape.ofBoxes(0, 0, 0, 16, 16, 16).isFull());
    assertTrue(BlockShape.EMPTY.isEmpty());
  }

  @Test
  void aBoxNeedsSixEdges() {
    assertThrows(IllegalArgumentException.class, () -> BlockShape.ofBoxes(1, 2, 3));
  }
}
