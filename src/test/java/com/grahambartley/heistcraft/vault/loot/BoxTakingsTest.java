package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.awareness.Crime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxTakingsTest {

  @ParameterizedTest
  @CsvSource({
    "false,false,false,LOOTED",
    "false,false,true,LOOTED",
    "true,false,false,EXTRA_BOX",
    "false,true,false,TOP_PRIZE",
    "true,true,false,EXTRA_BOX TOP_PRIZE",
    "true,true,true,EXTRA_BOX TOP_PRIZE"
  })
  @DisplayName("taking a box commits every crime its rules name")
  void crimesOfABoxTaking(
      final boolean extraBox,
      final boolean topPrize,
      final boolean quietPrize,
      final String crimes) {
    final List<Crime> expected = Arrays.stream(crimes.split(" ")).map(Crime::valueOf).toList();
    assertEquals(expected, BoxTakings.crimesOf(new BoxTakeRules(extraBox, topPrize, quietPrize)));
  }
}
