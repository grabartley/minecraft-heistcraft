package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultStepsTest {

  private static final VaultSteps STEPS =
      new VaultSteps(List.of(new VaultStepPlan.Step(new BlockPos(4, 70, 8), Direction.EAST, 66)));

  @ParameterizedTest
  @CsvSource({
    "4,66,8,false",
    "4,67,8,true",
    "4,70,8,true",
    "4," + (70 + VaultStepPlan.HEADROOM) + ",8,true",
    "4," + (71 + VaultStepPlan.HEADROOM) + ",8,false",
    "5,70,8,false",
    "4,70,9,false"
  })
  @DisplayName("steps hold their tread, the headroom over it and the column under it to the ground")
  void holds(final int x, final int y, final int z, final boolean expected) {
    assertEquals(expected, STEPS.holds(new BlockPos(x, y, z)));
  }
}
