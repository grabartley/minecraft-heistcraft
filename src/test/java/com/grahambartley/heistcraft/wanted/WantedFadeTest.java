package com.grahambartley.heistcraft.wanted;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WantedFadeTest {

  @ParameterizedTest
  @CsvSource({"20,20,20", "20,0,20", "20,11000,11000", "20,-5000,20", "-3,-9,0"})
  @DisplayName("a skipped night counts, and turning the clock back never does")
  void timePassed(final long world, final long day, final long passed) {
    assertEquals(passed, WantedFade.passed(world, day));
  }

  @ParameterizedTest
  @CsvSource({"20,false,20", "20,true,40", "0,true,0"})
  @DisplayName("time counts twice while a player lies low")
  void lyingLow(final long passed, final boolean low, final long faded) {
    assertEquals(faded, WantedFade.faded(passed, low));
  }

  @ParameterizedTest
  @CsvSource({
    "0,0,1,1000,0,1,false",
    "0,0,1,1001,0,1,true",
    "0,0,1,-800,800,1,true",
    "800,0,1,100,0,8,false",
    "0,0,1,126,0,8,true"
  })
  @DisplayName("far is over 1000 blocks across, with Nether blocks counted as eight")
  void far(
      final int fromX,
      final int fromZ,
      final double fromScale,
      final int toX,
      final int toZ,
      final double toScale,
      final boolean isFar) {
    assertEquals(
        isFar,
        WantedFade.isFar(
            new BlockPos(fromX, 0, fromZ), fromScale, new BlockPos(toX, 300, toZ), toScale));
  }
}
