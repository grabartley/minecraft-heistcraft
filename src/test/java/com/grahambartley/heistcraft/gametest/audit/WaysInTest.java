package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WaysInTest {

  private static Template tunnel() {
    final List<Template.Block> blocks = new ArrayList<>();
    for (int x = 0; x < 3; x++) {
      for (int z = 0; z < 3; z++) {
        for (int y = 0; y < 4; y++) {
          final boolean hollow = z == 1 && (y == 1 || y == 2);
          blocks.add(
              new Template.Block(
                  x, y, z, hollow ? "minecraft:air" : "minecraft:stone", Map.of(), null));
        }
      }
    }
    return new Template("tunnel", 3, 4, 3, blocks, List.of());
  }

  @Test
  @DisplayName("a tunnel that runs out of the piece is a way in at each end")
  void tunnelsAreWaysIn() {
    final StructureDef structure = new StructureDef("s", "p", 0, OptionalInt.empty(), false);
    final Layout layout =
        new Layout("l", structure, List.of(new PlacedPiece(tunnel(), 0, 0, 0, 0)), List.of());
    final AuditSite site = new LayoutSites(new ShapeBook()).site(layout);
    assertEquals(2, site.waysIn().size());
  }
}
