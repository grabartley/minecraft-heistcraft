package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.dye.DoorDye;
import java.util.Optional;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WholeLeafModelsTest {

  @ParameterizedTest
  @CsvSource({"door_leaves/keep_door.json, keep_door", "door_leaves/gold_door.json, gold_door"})
  @DisplayName("an index file is named after its door style")
  void anIndexFileIsNamedAfterItsStyle(final String path, final String style) {
    assertEquals(style, WholeLeafModels.styleOf(Identifier.of("heistcraft", path)));
  }

  @Test
  @DisplayName("a style with no index loaded has no pieces")
  void aStyleWithNoIndexHasNoPieces() {
    assertEquals(
        Optional.empty(),
        WholeLeafModels.piece("barn_door", 1, 2, 0, 0, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("a style missing a piece is reported once, not every frame")
  void aMissingPieceIsReportedOncePerStyle() {
    assertTrue(WholeLeafModels.reportMissing("lost_door"));
    assertFalse(WholeLeafModels.reportMissing("lost_door"));
    assertTrue(WholeLeafModels.reportMissing("stray_door"));
  }
}
