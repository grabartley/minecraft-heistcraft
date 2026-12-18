package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MintHeadTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:cobblestone", "b, minecraft:cobbled_deepslate"})
  void theHeadIsBuiltFromItsVariantStone(final String variant, final String base) {
    final Template t = MintHead.build(variant);
    assertEquals(base, t.get(1, 0, 1));
    assertEquals(base, t.jigsaws().get(0).finalState());
  }

  @Test
  void aLadderLeadsDownToTheVent() {
    final Template t = MintHead.build("a");
    assertEquals("minecraft:ladder[facing=north]", t.get(5, 3, 5));
    assertEquals("heistcraft:vault/mint/vent", t.jigsaws().get(0).pool());
  }

  @Test
  void opensIntoTheMineWithADoorwayRatherThanADoor() {
    final Template t = MintHead.build("a");
    assertEquals("minecraft:air", t.get(5, 1, 3));
    assertEquals("minecraft:air", t.get(5, 2, 3));
  }
}
