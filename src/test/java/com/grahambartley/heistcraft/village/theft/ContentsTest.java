package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ContentsTest {

  @Test
  @DisplayName("an item that is not there counts as none of it")
  void missing() {
    final Contents<String> contents = new Contents<>(Map.of("bread", 3));
    assertEquals(3, contents.of("bread"));
    assertEquals(0, contents.of("apple"));
    assertEquals(0, Contents.<String>none().of("bread"));
  }
}
