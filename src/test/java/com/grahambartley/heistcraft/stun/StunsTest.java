package com.grahambartley.heistcraft.stun;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.shared.guns.api.GunEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StunsTest {

  private static final long NOW = 500L;

  private final MobEntity mob = mock(MobEntity.class);

  @BeforeAll
  static void register() {
    Stuns.register();
  }

  @BeforeEach
  void standAMob() {
    final ServerWorld world = mock(ServerWorld.class);
    when(world.getTime()).thenReturn(NOW);
    when(mob.getWorld()).thenReturn(world);
    when(mob.getNavigation()).thenReturn(mock(EntityNavigation.class));
    when(mob.getVelocity()).thenReturn(Vec3d.ZERO);
    doReturn(mock(Brain.class)).when(mob).getBrain();
    doReturn(EntityType.COW).when(mob).getType();
    when(mob.getAttachedOrElse(any(), any())).thenAnswer(call -> call.getArgument(1));
  }

  @ParameterizedTest(name = "Long Night {0}")
  @CsvSource({"0, 2400", "1, 3600"})
  @DisplayName("a creature knocked out by a player stays out by that player's skill")
  void knockOut(final int rank, final long ticks) {
    Stuns.knockOut(mob, SkilledPlayers.knowing("ghost/long_night", rank));
    verify(mob).setAttached(any(), eq(NOW + ticks));
  }

  @ParameterizedTest(name = "Long Night {0}")
  @CsvSource({"0, 2400", "1, 3600"})
  @DisplayName("a creature subdued by a round stays out by the shooter's skill")
  void subdue(final int rank, final long ticks) {
    final ServerPlayerEntity shooter = SkilledPlayers.knowing("ghost/long_night", rank);
    final DamageSource shot = mock(DamageSource.class);
    when(shot.getAttacker()).thenReturn(shooter);
    GunEvents.SUBDUED.invoker().subdued(mob, shot);
    verify(mob).setAttached(any(), eq(NOW + ticks));
  }

  @ParameterizedTest(name = "Long Night {0}")
  @CsvSource({"0, 1200", "1, 1800"})
  @DisplayName("a creature sedated by a player sleeps by that player's skill")
  void sedate(final int rank, final long ticks) {
    Stuns.sedate(mob, SkilledPlayers.knowing("ghost/long_night", rank));
    verify(mob).setAttached(any(), eq(NOW + ticks));
  }

  @Test
  @DisplayName("a player's own skill never reaches another player")
  void playersAreSpared() {
    final var target = SkilledPlayers.knowing("ghost/long_night", 0);
    Stuns.knockOut(target, SkilledPlayers.knowing("ghost/long_night", 1));
    verify(target, never()).setAttached(any(), any());
  }
}
