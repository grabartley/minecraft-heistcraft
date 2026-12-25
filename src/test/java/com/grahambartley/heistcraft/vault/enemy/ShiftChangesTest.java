package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.shared.awareness.api.AwarenessSearchGoal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ShiftChangesTest {

  @ParameterizedTest(name = "at {0} the next is at {1}")
  @CsvSource({"6000, 13000", "18000, 24000", "30000, 37000"})
  @DisplayName("a world tells when its guards next change shift")
  void nextAt(final long timeOfDay, final long expected) {
    final World world = mock(World.class);
    when(world.getTimeOfDay()).thenReturn(timeOfDay);
    assertEquals(expected, ShiftChanges.nextAt(world));
  }

  private enum Occupied {
    DEAD(guard -> when(guard.isAlive()).thenReturn(false)),
    LYING(guard -> when(guard.isLying()).thenReturn(true)),
    ON_A_BOUNTY(guard -> when(guard.bountyParty()).thenReturn(Optional.of(UUID.randomUUID()))),
    CHASING(guard -> when(guard.getTarget()).thenReturn(mock(LivingEntity.class))),
    HEARD_A_NOISE(guard -> HeardNoises.tell(List.of(guard), HeardNoise.noise(BlockPos.ORIGIN, 0L))),
    SEARCHING(guard -> isDoing(guard, AwarenessSearchGoal.class, true)),
    RINGING_THE_BELL(guard -> isDoing(guard, RingBellGoal.class, true)),
    WALKING_TO_A_NOISE(guard -> isDoing(guard, WalkToNoiseGoal.class, true)),
    RUNNING_TO_A_SHOT(guard -> isDoing(guard, RunToShotGoal.class, true));

    private final Consumer<CountingOrderEntity> begin;

    Occupied(final Consumer<CountingOrderEntity> begin) {
      this.begin = begin;
    }
  }

  private static void isDoing(
      final CountingOrderEntity guard, final Class<? extends Goal> kind, final boolean running) {
    final PrioritizedGoal goal = mock(PrioritizedGoal.class);
    when(goal.isRunning()).thenReturn(running);
    when(goal.getGoal()).thenReturn(mock(kind));
    when(guard.goals()).thenAnswer(asked -> Stream.of(goal));
  }

  private static CountingOrderEntity guardOnDuty() {
    final CountingOrderEntity guard = mock(CountingOrderEntity.class);
    final World world = mock(World.class);
    when(guard.getWorld()).thenReturn(world);
    when(guard.getUuid()).thenReturn(UUID.randomUUID());
    when(guard.isAlive()).thenReturn(true);
    when(guard.bountyParty()).thenReturn(Optional.empty());
    isDoing(guard, WalkRouteGoal.class, true);
    return guard;
  }

  @Test
  @DisplayName("a guard on his round is free to change shift")
  void onDutyIsFree() {
    assertTrue(ShiftChanges.isFree(mock(ServerWorld.class), guardOnDuty()));
  }

  @Test
  @DisplayName("so is one who could ring the bell but is not doing so")
  void aBellNobodyRingsKeepsNobody() {
    final CountingOrderEntity guard = guardOnDuty();
    isDoing(guard, RingBellGoal.class, false);
    assertTrue(ShiftChanges.isFree(mock(ServerWorld.class), guard));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Occupied.class)
  @DisplayName("a guard with something more pressing skips the shift change")
  void occupiedGuardsSkipIt(final Occupied occupied) {
    final CountingOrderEntity guard = guardOnDuty();
    occupied.begin.accept(guard);
    assertFalse(ShiftChanges.isFree(mock(ServerWorld.class), guard));
  }
}
