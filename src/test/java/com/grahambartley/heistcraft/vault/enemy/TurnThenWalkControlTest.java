package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TurnThenWalkControlTest {

  private final MobEntity mob = mock(MobEntity.class, RETURNS_DEEP_STUBS);
  private final TurnThenWalkControl control = new TurnThenWalkControl(mob);

  @BeforeEach
  void standsAtTheOrigin() {
    when(mob.getTarget()).thenReturn(null);
    when(mob.getBlockPos()).thenReturn(BlockPos.ORIGIN);
    when(mob.getWorld().getBlockState(BlockPos.ORIGIN)).thenReturn(Blocks.AIR.getDefaultState());
  }

  private void walkSouthFacing(final float yaw) {
    when(mob.getYaw()).thenReturn(yaw);
    control.moveTo(0.0, 0.0, 5.0, 1.0);
    control.tick();
  }

  @ParameterizedTest(name = "{0} degrees off: turns {1}")
  @CsvSource({"0, false", "39, false", "41, true", "-41, true", "90, true", "180, true"})
  @DisplayName("he stops to turn when the way he is going is well off to one side")
  void stopsToTurn(final float off, final boolean turns) {
    walkSouthFacing(off);
    assertEquals(turns, control.isTurning());
  }

  @ParameterizedTest(name = "{0} degrees left: still turning {1}")
  @CsvSource({"30, true", "6, true", "4, false"})
  @DisplayName("once he has stopped he turns all the way before he walks on")
  void finishesTheTurn(final float left, final boolean turning) {
    walkSouthFacing(120.0f);
    walkSouthFacing(left);
    assertEquals(turning, control.isTurning());
  }

  @Test
  @DisplayName("he never stops to turn while he is after someone")
  void chasesWithoutStopping() {
    when(mob.getTarget()).thenReturn(mock(PlayerEntity.class));
    walkSouthFacing(180.0f);
    assertFalse(control.isTurning());
  }

  @Test
  @DisplayName("he does not turn when he has nowhere to go")
  void standsStill() {
    walkSouthFacing(180.0f);
    assertTrue(control.isTurning());
    control.tick();
    assertFalse(control.isTurning());
  }
}
