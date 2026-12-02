package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorPlacedCriterionTest {

  @ParameterizedTest
  @CsvSource({
    "2,1,false,1,2,false,false",
    "2,1,false,2,2,false,true",
    "5,5,false,5,4,false,false",
    "5,5,false,4,5,false,false",
    "5,5,false,5,5,false,true",
    "5,5,false,6,6,true,true",
    "1,1,true,2,2,false,false",
    "1,1,true,2,2,true,true"
  })
  @DisplayName("a placed door counts when it reaches the size and shape asked for")
  void matchesSizeAndShape(
      final int minWidth,
      final int minHeight,
      final boolean mustBeDouble,
      final int width,
      final int height,
      final boolean isDouble,
      final boolean expected) {
    assertEquals(
        expected,
        new DoorPlacedCriterion.Conditions(Optional.empty(), minWidth, minHeight, mustBeDouble)
            .matches(width, height, isDouble));
  }
}
