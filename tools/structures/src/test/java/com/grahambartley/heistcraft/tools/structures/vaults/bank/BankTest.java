package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BankTest {

  private final List<Template> templates = new Bank().build().templates();

  @Test
  void buildsThreeLevelsAndRoomsPerVariantAndAHallPerBiome() {
    assertEquals(2 * (3 * 2 + 3) + 3 * 2, templates.size());
  }

  @ParameterizedTest
  @CsvSource({
    "vault/bank/level_iron_a, heistcraft:vault/weathered_masonry",
    "vault/bank/cistern_b, minecraft:empty",
    "vault/bank/desert/hall_a, minecraft:empty"
  })
  void weathersTheUndergroundPieces(final String path, final String processors) {
    assertEquals(
        processors,
        templates.stream()
            .filter(t -> t.path().equals(path))
            .findFirst()
            .orElseThrow()
            .processors());
  }
}
