package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SizeTest {

  @Test
  void readsAListOfSizes() {
    assertEquals(List.of(new Size(1, 2), new Size(5, 5)), Size.parseList("1x2,5x5"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"3", "1x2x3", "ax2"})
  void rejectsMalformedSizes(final String text) {
    assertThrows(IllegalArgumentException.class, () -> Size.parse(text));
  }
}
