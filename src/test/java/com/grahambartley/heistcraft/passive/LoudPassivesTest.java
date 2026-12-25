package com.grahambartley.heistcraft.passive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.skill.ShippedSkills;
import com.grahambartley.heistcraft.skill.SkillSwitch;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.shared.skills.api.PowerUse;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LoudPassivesTest {

  private static final double HEAVY = 0.10;
  private static final double VERY_HEAVY = 0.25;

  @AfterEach
  void switchBackOn() {
    SkillSwitch.useClientSettings(() -> SkillConfig.DEFAULT);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 1", "1, 0.9", "2, 0.8", "3, 0.7"})
  @DisplayName("Grit cuts damage, Fast Hands reloads and recoil, and Drill Hand the drill")
  void cuts(final int rank, final double left) {
    assertEquals(left, LoudPassives.damageTakenLeft(knowing("loud/grit", rank)), 1e-9);
    assertEquals(left, LoudPassives.reloadTimeLeft(knowing("loud/fast_hands", rank)), 1e-9);
    assertEquals(left, LoudPassives.recoilLeft(knowing("loud/fast_hands", rank)), 1e-9);
    assertEquals(left, LoudPassives.drillTimeLeft(knowing("loud/drill_hand", rank)), 1e-9);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 0.10, 0.25, false", "1, 0.05, 0.15, false", "2, 0, 0.10, true"})
  @DisplayName("Heavy Lifter lightens both bags, and its second rank sprints with any")
  void heavyLifter(
      final int rank, final double heavy, final double veryHeavy, final boolean sprints) {
    final ServerPlayerEntity player = knowing("loud/heavy_lifter", rank);
    assertEquals(heavy, LoudPassives.heavyBagSlow(player, HEAVY), 1e-9);
    assertEquals(veryHeavy, LoudPassives.veryHeavyBagSlow(player, VERY_HEAVY), 1e-9);
    assertEquals(sprints, LoudPassives.sprintsAtAnyWeight(player));
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 0, 1, 1", "1, 100, 1.25, 0.5"})
  @DisplayName("First Through The Door lasts five seconds, hits harder and halves aiming")
  void firstThroughTheDoor(
      final int rank, final int ticks, final double damage, final double aimLeft) {
    final ServerPlayerEntity player = knowing("loud/first_through_the_door", rank);
    assertEquals(ticks, LoudPassives.doorwayTicks(player));
    assertEquals(damage, LoudPassives.doorwayDamage(player), 1e-9);
    assertEquals(aimLeft, LoudPassives.doorwayAimTimeLeft(player), 1e-9);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 0, 0", "1, 4, 40"})
  @DisplayName("Last One Standing leaves two hearts and two safe seconds")
  void lastOneStanding(final int rank, final float health, final int safeTicks) {
    final ServerPlayerEntity player = knowing("loud/last_one_standing", rank);
    assertEquals(health, LoudPassives.lastStandHealth(player));
    assertEquals(safeTicks, LoudPassives.lastStandSafeTicks(player));
  }

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({
    "0, loud/showdown, 0",
    "1, loud/showdown, 0.2",
    "1, loud/kick_it_in, 0.2",
    "1, ghost/whistle, 0",
    "1, con/smooth_talk, 0"
  })
  @DisplayName("Last One Standing shortens the cooldown of Loud powers only")
  void cooldowns(final int rank, final String power, final double share) {
    final ServerPlayerEntity player = knowing("loud/last_one_standing", rank);
    final PowerUse use =
        PowerUse.by(
            player,
            ShippedSkills.id(power),
            ShippedSkills.data()
                .skill(ShippedSkills.id(power))
                .flatMap(skill -> skill.power())
                .orElseThrow());
    assertEquals(share == 0 ? List.of() : List.of(share), LoudPassives.cooldownCuts(player, use));
  }

  @Test
  @DisplayName("no skill works while skills are switched off")
  void switchedOff() {
    final ServerPlayerEntity player = knowing("loud/grit", 1);
    SkilledPlayers.teachWholeTree(player, "loud");
    when(player.getWorld().isClient()).thenReturn(true);
    assertTrue(LoudPassives.sprintsAtAnyWeight(player));

    SkillSwitch.useClientSettings(() -> new SkillConfig(false, 100));

    assertEquals(1.0, LoudPassives.damageTakenLeft(player));
    assertEquals(1.0, LoudPassives.reloadTimeLeft(player));
    assertEquals(1.0, LoudPassives.recoilLeft(player));
    assertEquals(1.0, LoudPassives.drillTimeLeft(player));
    assertEquals(HEAVY, LoudPassives.heavyBagSlow(player, HEAVY));
    assertEquals(VERY_HEAVY, LoudPassives.veryHeavyBagSlow(player, VERY_HEAVY));
    assertFalse(LoudPassives.sprintsAtAnyWeight(player));
    assertEquals(0, LoudPassives.doorwayTicks(player));
    assertEquals(1.0, LoudPassives.doorwayDamage(player));
    assertEquals(0.0f, LoudPassives.lastStandHealth(player));
  }

  private static ServerPlayerEntity knowing(final String skill, final int rank) {
    return SkilledPlayers.knowing(skill, rank);
  }
}
