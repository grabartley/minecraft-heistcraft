package com.grahambartley.heistcraft.passive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.skill.ShippedSkills;
import com.grahambartley.heistcraft.skill.SkillSwitch;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.shared.skills.api.PowerUse;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GhostPassivesTest {

  @AfterEach
  void switchBackOn() {
    SkillSwitch.useClientSettings(() -> SkillConfig.DEFAULT);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 1, 0", "1, 0.75, 1", "2, 0.5, 2", "3, 0.25, 3"})
  @DisplayName("Light Feet cuts the heat of a sprint and adds to a safe fall")
  void lightFeet(final int rank, final double heatLeft, final double blocks) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/light_feet", rank);
    assertEquals(heatLeft, GhostPassives.sprintHeatLeft(player), 1e-9);
    assertEquals(blocks, GhostPassives.extraSafeFall(player));
  }

  @ParameterizedTest(name = "rank {0}, sneaking {1}, usual {2}")
  @CsvSource({
    "0, true, 16, 16",
    "1, true, 16, 7",
    "2, true, 16, 6",
    "3, true, 16, 5",
    "3, true, 4, 4",
    "3, false, 16, 16"
  })
  @DisplayName("Low Profile shortens sight of a sneaking player and never lengthens it")
  void lowProfile(final int rank, final boolean sneaking, final double usual, final double range) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/low_profile", rank);
    when(player.isSneaking()).thenReturn(sneaking);
    assertEquals(range, GhostPassives.sightRange(player, usual));
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 1", "1, 0.9", "2, 0.8", "3, 0.7"})
  @DisplayName("Soft Touch slows the strain on a pick")
  void softTouch(final int rank, final double left) {
    assertEquals(
        left, GhostPassives.pickStrainLeft(SkilledPlayers.knowing("ghost/soft_touch", rank)), 1e-9);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 0.3", "1, 0.45", "2, 0.6"})
  @DisplayName("Quick Crouch raises the sneaking speed")
  void quickCrouch(final int rank, final double speed) {
    assertEquals(
        speed, GhostPassives.sneakSpeed(SkilledPlayers.knowing("ghost/quick_crouch", rank), 0.3));
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 0.6, false", "1, 0.8, false", "2, 1, true"})
  @DisplayName("Dead Weight speeds up a carrier, and its second rank catches bodies")
  void deadWeight(final int rank, final double speed, final boolean catches) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/dead_weight", rank);
    assertEquals(speed, GhostPassives.bodyCarrySpeed(player, 0.6));
    assertEquals(catches, GhostPassives.catchesBodies(player));
  }

  @ParameterizedTest(name = "rank {0}, {1} ticks")
  @CsvSource({"0, 2400, 2400", "1, 2400, 3600", "0, 1200, 1200", "1, 1200, 1800"})
  @DisplayName("Long Night keeps a creature down half as long again")
  void longNight(final int rank, final int usual, final int ticks) {
    assertEquals(
        ticks, GhostPassives.ticksDown(SkilledPlayers.knowing("ghost/long_night", rank), usual));
  }

  @Test
  @DisplayName("a creature put down by nobody, or by another creature, stays down as usual")
  void nobodysTakedown() {
    assertEquals(2400, GhostPassives.ticksDown(null, 2400));
    assertEquals(2400, GhostPassives.ticksDown(mock(Entity.class), 2400));
  }

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({
    "0, ghost/whistle, 0",
    "1, ghost/whistle, 0.2",
    "1, ghost/blind_spot, 0.2",
    "1, con/smooth_talk, 0",
    "1, loud/showdown, 0"
  })
  @DisplayName("Long Night shortens the cooldown of Ghost powers only")
  void cooldowns(final int rank, final String power, final double share) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/long_night", rank);
    final PowerUse use =
        PowerUse.by(
            player,
            ShippedSkills.id(power),
            ShippedSkills.data()
                .skill(ShippedSkills.id(power))
                .flatMap(skill -> skill.power())
                .orElseThrow());
    assertEquals(share == 0 ? List.of() : List.of(share), GhostPassives.cooldownCuts(player, use));
  }

  @Test
  @DisplayName("no skill works while skills are switched off")
  void switchedOff() {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/long_night", 1);
    SkilledPlayers.teachWholeTree(player, "ghost");
    when(player.isSneaking()).thenReturn(true);
    when(player.getWorld().isClient()).thenReturn(true);
    assertTrue(GhostPassives.catchesBodies(player));

    SkillSwitch.useClientSettings(() -> new SkillConfig(false, 100));

    assertEquals(1.0, GhostPassives.sprintHeatLeft(player));
    assertEquals(0.0, GhostPassives.extraSafeFall(player));
    assertEquals(16.0, GhostPassives.sightRange(player, 16.0));
    assertEquals(1.0, GhostPassives.pickStrainLeft(player));
    assertEquals(0.3, GhostPassives.sneakSpeed(player, 0.3));
    assertEquals(0.6, GhostPassives.bodyCarrySpeed(player, 0.6));
    assertEquals(false, GhostPassives.catchesBodies(player));
    assertEquals(2400, GhostPassives.ticksDown(player, 2400));
  }
}
