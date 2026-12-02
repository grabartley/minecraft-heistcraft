package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CustomsHouseTest {

  private final List<Template> templates = new CustomsHouse().build().templates();

  @Test
  void buildsFourPiecesPerVariantAndAHallPerGroup() {
    assertEquals(12, templates.size());
    assertTrue(
        templates.stream().anyMatch(t -> t.path().equals("vault/customs_house/cold/hall_b")));
  }

  @ParameterizedTest
  @CsvSource({
    "vault/customs_house/pier_a, heistcraft:vault/salt_worn_timber",
    "vault/customs_house/tunnel_b, heistcraft:vault/tidewashed",
    "vault/customs_house/temperate/hall_a, heistcraft:vault/tidewashed"
  })
  void weathersEachPieceForTheSea(final String path, final String processors) {
    assertEquals(
        processors,
        templates.stream()
            .filter(t -> t.path().equals(path))
            .findFirst()
            .orElseThrow()
            .processors());
  }
}
