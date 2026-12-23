package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrewSharesTest {

  @ParameterizedTest
  @CsvSource({"0,100", "1,100", "2,75", "3,60", "4,50", "5,45", "8,45"})
  @DisplayName("each crew size has its share, and five or more share the last one")
  void sharesBySize(final int crewSize, final int percent) {
    assertEquals(percent, CrewShares.DEFAULT.percentFor(crewSize));
  }

  @Test
  @DisplayName("shares are held between 10 and 100 percent and never rise with crew size")
  void sharesAreHeld() {
    assertEquals(
        List.of(100, 40, 40, 10, 10), new CrewShares(List.of(400, 40, 90, 3, 50)).percents());
  }

  @Test
  @DisplayName("a change that would make a bigger crew earn more is noticed on both sides")
  void risingIsNoticed() {
    assertTrue(CrewShares.DEFAULT.risesWith(1, 74));
    assertFalse(CrewShares.DEFAULT.risesWith(1, 75));
    assertTrue(CrewShares.DEFAULT.risesWith(3, 76));
    assertTrue(CrewShares.DEFAULT.risesWith(3, 49));
    assertFalse(CrewShares.DEFAULT.risesWith(3, 50));
    assertFalse(CrewShares.DEFAULT.risesWith(5, 10));
    assertTrue(CrewShares.DEFAULT.risesWith(5, 51));
  }

  @Test
  @DisplayName("changing one size keeps the others")
  void changingOneKeepsTheOthers() {
    assertEquals(List.of(100, 75, 55, 50, 45), CrewShares.DEFAULT.with(3, 55).percents());
  }

  @Test
  @DisplayName("every listed size needs a share")
  void everySizeNeedsAShare() {
    assertThrows(IllegalArgumentException.class, () -> new CrewShares(List.of(100, 50)));
    assertEquals(List.of(1, 2, 3, 4, 5), CrewShares.listedSizes());
  }
}
