package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChainSpanTest {

  @Test
  @DisplayName("a chain with no length is not drawn")
  void aSlackChainIsNotDrawn() {
    assertFalse(new ChainSpan(Vec3d.ZERO, new Vec3d(0.0, 0.01, 0.0)).isDrawn());
    assertTrue(new ChainSpan(Vec3d.ZERO, new Vec3d(0.0, 1.0, 0.0)).isDrawn());
  }

  @Test
  @DisplayName("a chain is whole blocks of links, then one part link")
  void aChainTilesByTheBlock() {
    assertEquals(
        List.of(1.0, 1.0, 0.5), new ChainSpan(Vec3d.ZERO, new Vec3d(2.5, 0.0, 0.0)).links());
  }

  @Test
  @DisplayName("a chain points from the moving end toward its anchor")
  void aChainPointsAtItsAnchor() {
    assertEquals(
        new Vec3d(0.0, 1.0, 0.0), new ChainSpan(Vec3d.ZERO, new Vec3d(0.0, 3.0, 0.0)).direction());
  }
}
