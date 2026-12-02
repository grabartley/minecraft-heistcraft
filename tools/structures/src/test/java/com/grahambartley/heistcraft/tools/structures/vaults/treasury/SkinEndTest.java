package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkinEndTest {

  @ParameterizedTest
  @CsvSource({"a, true", "b, false"})
  void variantABuildsWiderCornerTowers(final String variant, final boolean wide) {
    assertEquals(wide, SkinEnd.build(variant).get(5, 20, 10) != null);
  }

  @Test
  void hooksOntoTheVaultRoomEnd() {
    final Template t = SkinEnd.build("b");
    assertEquals(List.of(49, 48, 12), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals(new Pos(24, 20, 0), t.jigsaws().get(0).pos());
    assertEquals("treasury_skin_end", t.jigsaws().get(0).name());
  }
}
