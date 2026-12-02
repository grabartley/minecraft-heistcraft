package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CellStateTest {

  private static Map<String, String> want(
      final CellState state, final int row, final int column, final int width, final int height) {
    final Map<String, String> want = new LinkedHashMap<>();
    want.put("facing", "south");
    state.add(want, row, column, width, height);
    return want;
  }

  @ParameterizedTest
  @CsvSource({"0,none", "1,below", "2,above", "3,none"})
  void theDutchSplitSitsWhereTheTwoLeavesMeet(final int row, final String split) {
    assertEquals(split, want(CellState.dutchSplit(), row, 0, 1, 4).get("split"));
  }

  @ParameterizedTest
  @CsvSource({"3,0,1,open", "3,0,0,none", "3,1,1,none", "4,0,1,open", "4,0,2,none", "1,0,0,open"})
  void thePetFlapIsInTheMiddleColumnOfTheBottomRow(
      final int width, final int row, final int column, final String flap) {
    assertEquals(flap, want(CellState.petFlap("open"), row, column, width, 2).get("flap"));
  }

  @Test
  void stylesPickTheirOwnState() {
    assertEquals("below", want(CellState.forStyle("dutch_door", "shut"), 0, 0, 1, 2).get("split"));
    assertEquals("shut", want(CellState.forStyle("pet_door", "shut"), 0, 0, 1, 2).get("flap"));
    assertEquals(
        Map.of("facing", "south"), want(CellState.forStyle("oak_door", "shut"), 0, 0, 1, 2));
  }
}
