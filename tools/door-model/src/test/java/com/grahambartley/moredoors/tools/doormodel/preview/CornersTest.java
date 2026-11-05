package com.grahambartley.moredoors.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class CornersTest {

  private static final List<Object> A = List.of(4L, 16L, 2.5);
  private static final List<Object> B = List.of(1.0, 16.0, 3L);

  @Test
  void lowTakesEachSmallerValueAndKeepsTheFirstOnATie() {
    assertEquals(List.of(1.0, 16L, 2.5), Corners.low(A, B));
  }

  @Test
  void highTakesEachLargerValueAndKeepsTheFirstOnATie() {
    assertEquals(List.of(4L, 16L, 3L), Corners.high(A, B));
  }
}
