package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoalCellarTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:air", "b, minecraft:coal_block"})
  void variantBKeepsASpareBlockOfCoal(final String variant, final String block) {
    assertEquals(block, CoalCellar.build(variant).get(2, 3, 1));
  }

  @Test
  void linksTheLevelToTheRamp() {
    assertEquals("heistcraft:vault/bank/coal_ramp", CoalCellar.build("a").jigsaws().get(1).pool());
  }

  @Test
  void marksTheWayInFromTheCoalRamp() {
    assertEquals(
        List.of(new Pos(6, 3, 3)),
        CoalCellar.build("a").fixtures().stream()
            .filter(f -> f.kind().equals("coal_cellar_way"))
            .map(Fixture::pos)
            .toList());
  }
}
