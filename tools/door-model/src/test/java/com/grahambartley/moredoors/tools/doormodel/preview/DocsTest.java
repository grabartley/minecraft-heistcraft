package com.grahambartley.moredoors.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DocsTest {

  @Test
  void numbersGivesAListThatCanChange() {
    final List<Object> numbers = Docs.numbers(1L, 2.5);
    numbers.set(0, 3L);
    assertEquals(List.of(3L, 2.5), numbers);
  }

  @Test
  void copyIsDeepAndKeepsNumberTypes() {
    final Map<String, Object> doc = new LinkedHashMap<>();
    doc.put("from", new ArrayList<>(List.of(1L, 2.0)));
    final Map<String, Object> copy = Docs.map(Docs.copy(doc));
    Docs.list(copy.get("from")).set(0, 9L);
    assertEquals(List.of(1L, 2.0), doc.get("from"));
    assertEquals(List.of(9L, 2.0), copy.get("from"));
    assertNotSame(doc.get("from"), copy.get("from"));
  }
}
