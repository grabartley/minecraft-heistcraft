package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UnawareRulesTest {

  private static final Vec3d EYE = new Vec3d(10.0, 65.6, -20.0);
  private static final float SOUTH = 0.0f;

  @ParameterizedTest(name = "{0} degrees off the back is behind: {1}")
  @CsvSource({
    "0, true",
    "30, true",
    "-30, true",
    "59, true",
    "-59, true",
    "61, false",
    "-61, false",
    "90, false",
    "180, false"
  })
  @DisplayName("behind means within 60 degrees of the middle of the back, on either side")
  void withinSixtyDegreesOfTheBack(final double offBack, final boolean behind) {
    final double turn = Math.toRadians(offBack);
    final Vec3d from = EYE.add(3.0 * Math.sin(turn), 0.0, -3.0 * Math.cos(turn));
    assertEquals(behind, UnawareRules.fromBehind(EYE, SOUTH, from));
  }

  @ParameterizedTest(name = "facing {0}, struck from ({1}, {2}): {3}")
  @CsvSource({
    "90, 2, 0, true",
    "90, -2, 0, false",
    "180, 0, 2, true",
    "180, 0, -2, false",
    "-90, -2, 0, true",
    "-90, 2, 0, false",
    "450, 2, 0, true"
  })
  @DisplayName("the back turns with the target, however many times it has spun round")
  void turnsWithTheTarget(
      final float facing, final double x, final double z, final boolean behind) {
    assertEquals(behind, UnawareRules.fromBehind(EYE, facing, EYE.add(x, 0.0, z)));
  }

  @ParameterizedTest(name = "{0} blocks up still counts as behind")
  @CsvSource({"-1.5", "0", "1.5"})
  @DisplayName("height makes no difference to being behind")
  void heightIsIgnored(final double up) {
    assertEquals(true, UnawareRules.fromBehind(EYE, SOUTH, EYE.add(0.0, up, -2.0)));
  }

  @ParameterizedTest(name = "seen at {0}, asked at {1}: forgotten {2}")
  @CsvSource({
    "1000, 1000, false",
    "1000, 1099, false",
    "1000, 1100, false",
    "1000, 1101, true",
    "1000, 5000, true",
    "1000, 999, true"
  })
  @DisplayName("a sighting is forgotten after 5 seconds, or when the clock has been wound back")
  void forgottenAfterFiveSeconds(final long seen, final long now, final boolean forgotten) {
    assertEquals(forgotten, UnawareRules.forgotten(seen, now));
  }
}
