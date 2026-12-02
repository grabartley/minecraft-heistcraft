package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorColumnTest {

  private static List<Arguments> columns() {
    return List.of(
        Arguments.of(0, 1, DoorColumn.ONLY),
        Arguments.of(0, 2, DoorColumn.FIRST),
        Arguments.of(1, 2, DoorColumn.LAST),
        Arguments.of(0, 3, DoorColumn.FIRST),
        Arguments.of(1, 3, DoorColumn.INNER),
        Arguments.of(2, 3, DoorColumn.LAST),
        Arguments.of(2, 5, DoorColumn.INNER),
        Arguments.of(4, 5, DoorColumn.LAST));
  }

  @ParameterizedTest(name = "column {0} of a leaf {1} wide is {2}")
  @MethodSource("columns")
  @DisplayName("only the ends of a leaf carry a stile, so the leaf frames itself once")
  void onlyTheEndsOfALeafCarryAStile(
      final int column, final int leafWidth, final DoorColumn expected) {
    assertEquals(expected, DoorColumn.forColumn(column, leafWidth));
  }

  @Test
  @DisplayName("each column serialises to the name the blockstate variants are keyed on")
  void eachColumnSerialisesToItsBlockstateName() {
    assertEquals("only", DoorColumn.ONLY.asString());
    assertEquals("first", DoorColumn.FIRST.asString());
    assertEquals("inner", DoorColumn.INNER.asString());
    assertEquals("last", DoorColumn.LAST.asString());
  }
}
