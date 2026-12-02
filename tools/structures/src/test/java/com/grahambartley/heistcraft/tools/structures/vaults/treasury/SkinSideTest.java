package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkinSideTest {

  @ParameterizedTest
  @CsvSource({"a, false", "b, true"})
  void onlyVariantBRaisesAMidTower(final String variant, final boolean tower) {
    assertEquals(tower, SkinSide.build(variant).get(17, 25, 5) != null);
  }

  @Test
  void hooksOntoTheVaultRoomSide() {
    final Template t = SkinSide.build("a");
    assertEquals(List.of(35, 36, 8), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals(new Pos(17, 20, 0), t.jigsaws().get(0).pos());
    assertEquals("treasury_room_side", t.jigsaws().get(0).target());
  }

  @Test
  void exemptsTheSteppedEndCourse() {
    assertEquals(
        List.of(new Pos(34, 1, 0), new Pos(34, 3, 0)),
        SkinSide.build("a").exemptions().stream()
            .filter(e -> e.rule().equals("OVERHANG"))
            .map(e -> e.pos())
            .toList());
  }
}
