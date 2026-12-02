package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafBandTest {

  private static final List<LeafBand> DUTCH = List.of(new LeafBand(0, 2), new LeafBand(2, 3));

  @ParameterizedTest
  @CsvSource({"0, 0", "1, 0", "2, 1", "4, 1"})
  void findsTheBandHoldingARow(final int row, final int band) {
    assertEquals(band, LeafBand.indexOf(DUTCH, row));
  }

  @Test
  void refusesARowInNoBand() {
    assertThrows(IllegalArgumentException.class, () -> LeafBand.indexOf(DUTCH, 5));
  }

  @Test
  void holdsOnlyItsOwnRows() {
    final LeafBand upper = new LeafBand(2, 3);

    assertFalse(upper.contains(1));
    assertTrue(upper.contains(2));
    assertTrue(upper.contains(4));
    assertFalse(upper.contains(5));
  }

  @ParameterizedTest
  @CsvSource({"-1, 2", "0, 0"})
  void refusesAnEmptyOrMisplacedBand(final int firstRow, final int rows) {
    assertThrows(IllegalArgumentException.class, () -> new LeafBand(firstRow, rows));
  }

  @Test
  void aWholeBandCoversTheDoor() {
    assertEquals(
        new LeafBand(0, 3),
        LeafBand.whole(new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 2, 3, 2)));
  }
}
