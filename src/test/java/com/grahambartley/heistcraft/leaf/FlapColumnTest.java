package com.grahambartley.heistcraft.leaf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FlapColumnTest {

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("an odd width puts the flap in the centre column whichever way the columns run")
  void anOddWidthUsesTheCentreColumn(final boolean rightward) {
    assertEquals(0, FlapColumn.of(1, rightward));
    assertEquals(1, FlapColumn.of(3, rightward));
    assertEquals(2, FlapColumn.of(5, rightward));
    assertEquals(4, FlapColumn.of(9, rightward));
  }

  @ParameterizedTest
  @CsvSource({"2,true,0", "2,false,1", "4,true,1", "4,false,2", "8,true,3", "8,false,4"})
  @DisplayName("an even width puts the flap in the column on the left of the centre line")
  void anEvenWidthUsesTheColumnLeftOfCentre(
      final int width, final boolean rightward, final int column) {
    assertEquals(column, FlapColumn.of(width, rightward));
  }

  @Test
  @DisplayName("a door with no width has no flap")
  void aDoorWithNoWidthHasNoFlap() {
    assertThrows(IllegalArgumentException.class, () -> FlapColumn.of(0, true));
  }
}
