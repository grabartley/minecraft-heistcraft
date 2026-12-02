package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DrawbridgeCrossingTest {

  @ParameterizedTest
  @CsvSource({"0,4,true", "4,0,true", "0,3,false", "1,4,false"})
  @DisplayName("a crossing touches both ends of the deck, from either side")
  void needsBothEnds(final int firstRow, final int lastRow, final boolean spans) {
    final DrawbridgeCrossing crossing =
        DrawbridgeCrossing.startingAt(BlockPos.ORIGIN, firstRow, true).steppedOn(lastRow, false);

    assertEquals(spans, crossing.spans(5));
  }

  @Test
  @DisplayName("water under any one step is water under the bridge")
  void waterAnywhereCounts() {
    assertTrue(
        DrawbridgeCrossing.startingAt(BlockPos.ORIGIN, 0, false)
            .steppedOn(1, true)
            .steppedOn(2, false)
            .spans(3));
  }

  @Test
  @DisplayName("a bridge over dry land is only a floor")
  void dryLandIsNotACrossing() {
    assertFalse(
        DrawbridgeCrossing.startingAt(BlockPos.ORIGIN, 0, false).steppedOn(2, false).spans(3));
  }
}
