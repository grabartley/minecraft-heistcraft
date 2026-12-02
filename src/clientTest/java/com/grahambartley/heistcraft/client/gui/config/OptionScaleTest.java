package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.config.option.ConfigChange;
import com.grahambartley.heistcraft.config.option.IntOption;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OptionScaleTest {
  private static final double TOLERANCE = 1.0e-9d;

  @ParameterizedTest(name = "value {0} sits at progress {1}")
  @CsvSource({"0,0.0", "100,0.5", "200,1.0", "-50,0.0", "500,1.0"})
  void mapsAValueOntoSliderProgress(final double value, final double expected) {
    assertEquals(expected, new OptionScale(0, 200, 1).toProgress(value), TOLERANCE);
  }

  @ParameterizedTest(name = "progress {0} is value {1}")
  @CsvSource({"0.0,0", "0.5,100", "1.0,200", "-1.0,0", "2.0,200"})
  void mapsSliderProgressBackOntoAValue(final double progress, final double expected) {
    assertEquals(expected, new OptionScale(0, 200, 1).toValue(progress), TOLERANCE);
  }

  @ParameterizedTest(name = "progress {0} snaps to {1}")
  @CsvSource({"0.0,1", "0.49,32", "1.0,64"})
  void snapsValuesOntoWholeSteps(final double progress, final double expected) {
    assertEquals(expected, new OptionScale(1, 64, 1).toValue(progress), TOLERANCE);
  }

  @Test
  void treatsAnEmptyRangeAsFullyLeft() {
    assertEquals(0.0d, new OptionScale(5, 5, 1).toProgress(5), TOLERANCE);
    assertEquals(5.0d, new OptionScale(5, 5, 1).toValue(1.0d), TOLERANCE);
  }

  @Test
  void takesItsBoundsFromAnIntOption() {
    final IntOption<Integer> option =
        new IntOption<>(
            "locks.keyringCapacity",
            1,
            64,
            subject -> subject,
            (subject, value) -> ConfigChange.accepted(value));

    assertEquals(new OptionScale(1, 64, 1), OptionScale.of(option));
  }

  @Test
  void rejectsAMaxBelowItsMin() {
    assertThrows(IllegalArgumentException.class, () -> new OptionScale(4, 1, 1));
  }

  @ParameterizedTest
  @CsvSource({"0.0", "-1.0"})
  void rejectsANonPositiveStep(final double step) {
    assertThrows(IllegalArgumentException.class, () -> new OptionScale(0, 1, step));
  }
}
