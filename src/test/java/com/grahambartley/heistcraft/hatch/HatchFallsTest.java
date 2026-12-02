package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchFallsTest {

  private static final DoorStructure HATCH =
      HatchLayout.structureFor(
          new HatchOpening(new BlockPos(0, 64, 0), 3, 3), Direction.NORTH, true);

  @ParameterizedTest
  @CsvSource({"1, 1, true", "3, 1, true", "4, 1, false", "1, -2, false"})
  @DisplayName("a fall counts below the hatch, with a block of drift")
  void spansItsColumn(final int x, final int z, final boolean spans) {
    assertEquals(spans, HatchFalls.spansColumn(HATCH, new BlockPos(x, 50, z)));
  }
}
