package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ApproachTest {

  private static final BlockPos SHOT = new BlockPos(10, 64, 10);
  private static final BlockPos OTHER_SHOT = new BlockPos(20, 64, 10);

  private final Approach approach = new Approach();

  @ParameterizedTest
  @CsvSource({"20,18.5,false", "20,19,false", "20,19.1,true", "20,20,true", "20,25,true"})
  @DisplayName("a walk that ends less than a block nearer than the last one is stuck")
  void needsABlockOfProgress(final double before, final double now, final boolean stuck) {
    assertFalse(approach.isStuck(SHOT, before));
    assertEquals(stuck, approach.isStuck(SHOT, now));
  }

  @Test
  @DisplayName("somewhere new to go is judged afresh")
  void anotherPlaceStartsAgain() {
    approach.isStuck(SHOT, 20.0);
    assertFalse(approach.isStuck(OTHER_SHOT, 20.0));
  }

  @Test
  @DisplayName("the same place stays out of reach until it is reset")
  void remembersUntilReset() {
    approach.isStuck(SHOT, 20.0);
    assertTrue(approach.isStuck(SHOT, 20.0));
    assertTrue(approach.isStuck(new BlockPos(SHOT), 20.0));
    approach.reset();
    assertFalse(approach.isStuck(SHOT, 20.0));
  }

  @Test
  @DisplayName("it is heading for the last place it was asked about")
  void knowsWhereItIsHeading() {
    assertFalse(approach.isHeadingFor(SHOT));
    approach.isStuck(SHOT, 20.0);
    assertTrue(approach.isHeadingFor(SHOT));
    assertFalse(approach.isHeadingFor(OTHER_SHOT));
  }
}
