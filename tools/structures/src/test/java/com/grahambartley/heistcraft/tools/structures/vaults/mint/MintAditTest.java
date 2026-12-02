package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MintAditTest {

  @ParameterizedTest
  @CsvSource({
    "0, vault/mint/adit_a, heistcraft:vault/mint/adit_far",
    "1, vault/mint/adit_far_a, heistcraft:vault/mint/adit_far_far",
    "2, vault/mint/adit_far_far_a, heistcraft:vault/mint/adit_end"
  })
  void eachAditLeadsToTheNext(final int far, final String path, final String next) {
    final Template t = MintAdit.adit("a", far);
    assertEquals(path, t.path());
    assertEquals(next, t.jigsaws().get(1).pool());
  }

  @Test
  void variantBHasACaveInAndFewerLanterns() {
    final Template t = MintAdit.adit("b", 0);
    assertEquals("minecraft:gravel", t.get(14, 3, 1));
    assertEquals("minecraft:air", t.get(8, 4, 3));
    assertEquals("minecraft:lantern[hanging=true]", MintAdit.adit("a", 0).get(8, 4, 3));
  }

  @Test
  void theMouthOpensToTheSurface() {
    final Template t = MintAdit.mouth("a");
    assertEquals("vault/mint/mouth_a", t.path());
    assertEquals("mint_adit_next", t.jigsaws().get(0).target());
  }
}
