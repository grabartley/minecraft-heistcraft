package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JoinsTest {

  private static AuditCell joined(final String... row) {
    final Sketch sketch =
        new Sketch()
            .use('p', Sketch.cell("minecraft:glass_pane"))
            .use('f', Sketch.cell("minecraft:oak_fence"))
            .use('n', Sketch.cell("minecraft:nether_brick_fence"))
            .use('w', Sketch.cell("minecraft:cobblestone_wall"))
            .use('g', Sketch.cell("minecraft:oak_fence_gate", "facing", "north"))
            .use('l', Sketch.cell("minecraft:oak_leaves"))
            .layer(1, row);
    Joins.apply(sketch.grid(), Sketch.BOOK);
    return sketch.grid().at(1, 1, 0);
  }

  private static String sides(final AuditCell cell) {
    return cell.property("west") + "," + cell.property("east");
  }

  @Test
  @DisplayName("a pane joins panes, walls and full blocks beside it, as placing a structure does")
  void paneJoins() {
    assertEquals("true,true", sides(joined("ppp")));
    assertEquals("true,true", sides(joined("#pw")));
    assertEquals("false,false", sides(joined(".p.")));
  }

  @Test
  @DisplayName("leaves are full but nothing joins them")
  void leavesDoNotJoin() {
    assertEquals("false,true", sides(joined("lp#")));
  }

  @Test
  @DisplayName("a fence joins its own kind and a gate that opens across it")
  void fenceJoins() {
    assertEquals("true,false", sides(joined("ffn")));
    assertEquals("true,true", sides(joined("gfg")));
  }

  @Test
  @DisplayName("a wall arm is low or none")
  void wallJoins() {
    assertEquals("low,none", sides(joined("#w.")));
  }

  @Test
  @DisplayName("a joined pane is a wall a player cannot slip past")
  void joinedPaneIsAWall() {
    assertEquals(3, joined("ppp").shape().boxes());
  }
}
