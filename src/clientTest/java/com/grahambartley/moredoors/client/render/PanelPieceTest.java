package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertThrows;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PanelPieceTest {

  @ParameterizedTest
  @CsvSource({"-0.1, 1.0", "0.0, 1.1", "0.5, 0.5", "0.7, 0.2"})
  @DisplayName("a piece must lie inside its cell and have some height")
  void aPieceLiesInsideItsCell(final double low, final double high) {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PanelPiece(BlockPos.ORIGIN, Vec3d.ZERO, low, high));
  }
}
