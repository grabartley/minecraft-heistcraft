package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MintTest {

  private final List<Template> templates = new Mint().build().templates();

  @Test
  void buildsNinePiecesInEachVariant() {
    assertEquals(18, templates.size());
  }

  @ParameterizedTest
  @CsvSource({
    "vault/mint/head_a, heistcraft:vault/sooted_masonry",
    "vault/mint/adit_far_b, minecraft:empty",
    "vault/mint/vault_room_a, heistcraft:vault/sooted_masonry",
    "vault/mint/reservoir_b, minecraft:empty"
  })
  void weathersOnlyTheBuiltPieces(final String path, final String processors) {
    assertEquals(
        processors,
        templates.stream()
            .filter(t -> t.path().equals(path))
            .findFirst()
            .orElseThrow()
            .processors());
  }
}
