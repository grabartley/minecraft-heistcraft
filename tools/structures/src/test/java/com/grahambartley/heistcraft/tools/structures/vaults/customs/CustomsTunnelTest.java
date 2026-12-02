package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CustomsTunnelTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:air", "b, minecraft:waxed_copper_grate"})
  void variantBGratesTheWalls(final String variant, final String wall) {
    assertEquals(wall, CustomsTunnel.build(variant).get(5, 2, 1));
  }

  @Test
  void runsFromTheStairsToTheVaultRoom() {
    final Template t = CustomsTunnel.build("a");
    assertEquals("heistcraft:vault/customs_house/vault_room", t.jigsaws().get(1).pool());
    assertEquals(
        new Pos(11, 2, 2),
        t.fixtures().stream()
            .filter(f -> f.kind().equals("way_out"))
            .findFirst()
            .orElseThrow()
            .pos());
  }
}
