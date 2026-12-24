package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VillageBellTest {

  @ParameterizedTest
  @CsvSource({"0.5,true", "48.4,true", "48.6,false", "-47.4,true", "-47.6,false"})
  @DisplayName("a golem answers the bell from within 48 blocks of it")
  void answers(final double x, final boolean answers) {
    assertEquals(answers, VillageBell.answers(new Vec3d(x, 64.5, 0.5), new BlockPos(0, 64, 0)));
  }
}
