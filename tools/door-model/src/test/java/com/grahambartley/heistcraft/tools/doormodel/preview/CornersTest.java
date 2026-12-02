package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

  @ParameterizedTest
  @CsvSource({"16,16.0,16,16", "0,-0.0,0,0", "1,2.5,1,2.5"})
  void minAndMaxKeepTheFirstValueOnATie(
      final String a, final String b, final String min, final String max) {
    assertEquals(number(min), Corners.min(number(a), number(b)));
    assertEquals(number(max), Corners.max(number(a), number(b)));
  }

  private static Object number(final String text) {
    return text.contains(".") ? (Object) Double.parseDouble(text) : (Object) Long.parseLong(text);
  }
}
