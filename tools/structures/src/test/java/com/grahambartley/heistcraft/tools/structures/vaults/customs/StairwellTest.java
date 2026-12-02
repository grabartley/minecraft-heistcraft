package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StairwellTest {

  @Test
  void aBareStairwellSpiralsDownFromTheTop() {
    final Stairwell.Built built = Stairwell.build("a", Stairwell.STAIR_ROWS);
    assertEquals(Stairwell.STAIR_ROWS, built.template().sizeY());
    assertEquals(2 - 3 * 15, built.end().y());
  }

  @ParameterizedTest
  @CsvSource({"a, minecraft:stone_bricks", "b, minecraft:prismarine_bricks"})
  void theCoreUsesTheVariantStone(final String variant, final String core) {
    assertEquals(core, Stairwell.build(variant).template().get(4, 1, 4));
  }

  @Test
  void theFinishedStairwellLeadsToTheTunnel() {
    final Template t = Stairwell.finished("a");
    assertEquals(
        List.of("customs_tunnel_out", "customs_stair_top"),
        t.jigsaws().stream().map(j -> j.name()).toList());
    assertTrue(t.fixtures().stream().anyMatch(f -> f.kind().equals("way_out")));
  }
}
