package com.grahambartley.heistcraft.passive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.awareness.NoticeRules;
import com.grahambartley.heistcraft.config.SkillConfig;
import com.grahambartley.heistcraft.skill.ShippedSkills;
import com.grahambartley.heistcraft.skill.SkillSwitch;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.heistcraft.vault.pocket.PocketRules;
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
class ConPassivesTest {

  @AfterEach
  void switchBackOn() {
    SkillSwitch.useClientSettings(() -> SkillConfig.DEFAULT);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 1", "1, 0.85", "2, 0.7", "3, 0.55"})
  @DisplayName("Straight Face slows every tell")
  void straightFace(final int rank, final double left) {
    assertEquals(
        left,
        Cuts.left(ConPassives.tellCuts(SkilledPlayers.knowing("con/straight_face", rank))),
        1e-9);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 10", "1, 5", "2, 0"})
  @DisplayName("Easy Stride lowers the tell of a sprint, then ends it")
  void easyStride(final int rank, final double tell) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("con/easy_stride", rank);
    assertEquals(tell, ConPassives.sprintingTell(player, NoticeRules.SPRINTING_PER_SECOND));
    assertEquals(8, ConPassives.staffOnlyTell(player, NoticeRules.STAFF_ONLY_PER_SECOND));
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 8", "1, 4", "2, 0"})
  @DisplayName("Belongs Here lowers the tell of a guarded room, then ends it")
  void belongsHere(final int rank, final double tell) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("con/belongs_here", rank);
    assertEquals(tell, ConPassives.staffOnlyTell(player, NoticeRules.STAFF_ONLY_PER_SECOND));
    assertEquals(10, ConPassives.sprintingTell(player, NoticeRules.SPRINTING_PER_SECOND));
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 40, 60, false", "1, 32, 50, false", "2, 24, 40, false", "3, 16, 30, true"})
  @DisplayName("Light Fingers shortens both holds, and its third rank always finds a staff key")
  void lightFingers(
      final int rank, final int pickpocket, final int impression, final boolean alwaysKey) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("con/light_fingers", rank);
    assertEquals(pickpocket, ConPassives.pickpocketTicks(player, PocketRules.TICKS));
    assertEquals(impression, ConPassives.keyImpressionTicks(player, PocketRules.IMPRESSION_TICKS));
    assertEquals(alwaysKey, ConPassives.alwaysFindsStaffKey(player));
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, false", "1, true"})
  @DisplayName("Nothing To See softens a first blown cover")
  void nothingToSee(final int rank, final boolean softens) {
    assertEquals(
        softens,
        ConPassives.softensFirstBlownCover(SkilledPlayers.knowing("con/nothing_to_see", rank)));
  }

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({
    "0, con/smooth_talk, 0",
    "1, con/smooth_talk, 0.2",
    "1, con/surprise_inspection, 0.2",
    "1, ghost/whistle, 0",
    "1, loud/showdown, 0"
  })
  @DisplayName("Nothing To See shortens the cooldown of Con powers only")
  void cooldowns(final int rank, final String power, final double share) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("con/nothing_to_see", rank);
    final PowerUse use =
        PowerUse.by(
            player,
            ShippedSkills.id(power),
            ShippedSkills.data()
                .skill(ShippedSkills.id(power))
                .flatMap(skill -> skill.power())
                .orElseThrow());
    assertEquals(share == 0 ? List.of() : List.of(share), ConPassives.cooldownCuts(player, use));
  }

  @Test
  @DisplayName("no skill works while skills are switched off")
  void switchedOff() {
    final ServerPlayerEntity player = SkilledPlayers.knowing("con/nothing_to_see", 1);
    SkilledPlayers.teachWholeTree(player, "con");
    when(player.getWorld().isClient()).thenReturn(true);
    assertTrue(ConPassives.alwaysFindsStaffKey(player));

    SkillSwitch.useClientSettings(() -> new SkillConfig(false, 100));

    assertEquals(List.of(), ConPassives.tellCuts(player));
    assertEquals(10, ConPassives.sprintingTell(player, NoticeRules.SPRINTING_PER_SECOND));
    assertEquals(8, ConPassives.staffOnlyTell(player, NoticeRules.STAFF_ONLY_PER_SECOND));
    assertEquals(40, ConPassives.pickpocketTicks(player, PocketRules.TICKS));
    assertEquals(60, ConPassives.keyImpressionTicks(player, PocketRules.IMPRESSION_TICKS));
    assertFalse(ConPassives.alwaysFindsStaffKey(player));
    assertFalse(ConPassives.softensFirstBlownCover(player));
  }
}
