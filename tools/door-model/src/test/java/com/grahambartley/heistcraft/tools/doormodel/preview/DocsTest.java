package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class DocsTest {

  @Test
  void numbersGivesAListThatCanChange() {
    final List<Object> numbers = Docs.numbers(1L, 2.5);
    numbers.set(0, 3L);
    assertEquals(List.of(3L, 2.5), numbers);
  }
}
