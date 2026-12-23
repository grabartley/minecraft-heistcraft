package com.grahambartley.heistcraft.client.render.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NetSheetTest {

  private static final double CLOSE = 1.0e-6;

  @Test
  @DisplayName("a net leaves folded, opens as it flies and stays open")
  void opens() {
    final double folded = NetSheet.flying(0.0f).at(1.0, 0.0).x;
    final double half = NetSheet.flying(2.0f).at(1.0, 0.0).x;
    final double open = NetSheet.flying(4.0f).at(1.0, 0.0).x;
    assertTrue(folded < half && half < open);
    assertEquals(open, NetSheet.flying(40.0f).at(1.0, 0.0).x, CLOSE);
  }

  @Test
  @DisplayName("the weighted corners of a flying net lead and its middle trails")
  void cornersLead() {
    final NetSheet net = NetSheet.flying(10.0f);
    assertTrue(net.at(1.0, 1.0).y > 0.0);
    assertTrue(net.at(0.0, 0.0).y < 0.0);
  }

  @Test
  @DisplayName("a net that caught something covers all of it, from over its head to its feet")
  void covers() {
    final NetSheet net = NetSheet.draped(0.6f, 1.95f);
    assertTrue(net.at(0.0, 0.0).y > 1.95);
    assertTrue(net.at(1.0, 0.0).y < 0.1);
    for (double across = -1.0; across <= 1.0; across += 0.05) {
      for (double along = -1.0; along <= 1.0; along += 0.05) {
        final Vec3d point = net.at(across, along);
        final boolean inside = Math.abs(point.x) < 0.3 && Math.abs(point.z) < 0.3 && point.y < 1.95;
        assertTrue(!inside, point.toString());
      }
    }
  }
}
