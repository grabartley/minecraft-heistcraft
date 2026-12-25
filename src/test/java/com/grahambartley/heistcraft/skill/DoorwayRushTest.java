package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.JobPlayers.Ground;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorwayRushTest {

  private static final long OPENED = 1000L;

  private static ServerPlayerEntity player(final int rank, final Ground ground) {
    return at(
        SkilledPlayers.remembering(JobPlayers.knowing("loud/first_through_the_door", rank, ground)),
        OPENED);
  }

  private static ServerPlayerEntity at(final ServerPlayerEntity player, final long time) {
    when(player.getWorld().getTime()).thenReturn(time);
    return player;
  }

  private static boolean rushingAt(final ServerPlayerEntity player, final long time) {
    DoorwayRush.show(at(player, time));
    return DoorwayRush.isOn(player);
  }

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({"0, JOB, false", "1, JOB, true", "1, HUNTED, false", "1, WILD, false"})
  @DisplayName("a forced door starts a rush for a player who has the skill and is in a ward")
  void starts(final int rank, final Ground ground, final boolean rushing) {
    final ServerPlayerEntity player = player(rank, ground);
    DoorwayRush.start(player);
    assertEquals(rushing, DoorwayRush.isOn(player));
  }

  @ParameterizedTest(name = "{0} ticks on")
  @CsvSource({"0, true", "99, true", "100, false", "101, false"})
  @DisplayName("the rush lasts five seconds")
  void lasts(final long ticks, final boolean rushing) {
    final ServerPlayerEntity player = player(1, Ground.JOB);
    DoorwayRush.start(player);
    assertEquals(rushing, rushingAt(player, OPENED + ticks));
  }

  @Test
  @DisplayName("a second door gives the five seconds again from the start")
  void again() {
    final ServerPlayerEntity player = player(1, Ground.JOB);
    DoorwayRush.start(player);
    DoorwayRush.start(at(player, OPENED + 60));
    assertTrue(rushingAt(player, OPENED + 159));
    assertFalse(rushingAt(player, OPENED + 160));
  }

  @Test
  @DisplayName("stepping outside stops the rush but not its clock")
  void outside() {
    final ServerPlayerEntity player = player(1, Ground.JOB);
    DoorwayRush.start(player);
    JobPlayers.walkTo(player, Ground.WILD);
    assertFalse(rushingAt(player, OPENED + 20));
    JobPlayers.walkTo(player, Ground.JOB);
    assertTrue(rushingAt(player, OPENED + 99));
    assertFalse(rushingAt(player, OPENED + 100));
  }

  @Test
  @DisplayName("no door, no rush")
  void never() {
    assertFalse(rushingAt(player(1, Ground.JOB), OPENED));
  }
}
