package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.AdvancementConfig;
import net.minecraft.advancement.AdvancementFrame;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class AdvancementExperienceTest {

  @ParameterizedTest
  @CsvSource({
    "TASK,50,100,0",
    "GOAL,50,100,50",
    "CHALLENGE,50,100,100",
    "GOAL,0,100,0",
    "CHALLENGE,50,0,0",
    "GOAL,7,13,7",
    "CHALLENGE,7,13,13"
  })
  @DisplayName("goals and challenges pay what the settings say, and tasks pay nothing")
  void paysByFrame(
      final AdvancementFrame frame, final int goalXp, final int challengeXp, final int expected) {
    assertEquals(
        expected,
        AdvancementExperience.amountFor(frame, new AdvancementConfig(goalXp, challengeXp)));
  }
}
