package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContentsTest {

  @ParameterizedTest
  @CsvSource({"3,1,false", "4,1,false", "2,1,true", "3,0,true", "9,0,true"})
  @DisplayName("fewer of anything means something was taken, whatever was put in")
  void lostAnything(final int bread, final int apples, final boolean taken) {
    final Contents<String> before = new Contents<>(Map.of("bread", 3, "apple", 1));
    assertEquals(
        taken, before.lostAnythingBy(new Contents<>(Map.of("bread", bread, "apple", apples))));
  }

  @Test
  @DisplayName("an emptied chest has lost something and an empty one cannot")
  void emptied() {
    final Contents<String> none = new Contents<>(Map.of());
    assertEquals(true, new Contents<>(Map.of("bread", 1)).lostAnythingBy(none));
    assertEquals(false, none.lostAnythingBy(none));
  }
}
