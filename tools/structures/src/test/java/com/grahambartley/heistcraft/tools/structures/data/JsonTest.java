package com.grahambartley.heistcraft.tools.structures.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class JsonTest {

  @Test
  void anObjectKeepsKeyOrderAndCanGrow() {
    final var object = Json.object("b", 1, "a", 2);
    object.put("c", 3);
    assertEquals(List.of("b", "a", "c"), List.copyOf(object.keySet()));
  }

  @Test
  void anArrayKeepsOrderAndCanGrow() {
    final List<Object> array = Json.array("x", 1);
    array.add(true);
    assertEquals(List.of("x", 1, true), array);
  }
}
