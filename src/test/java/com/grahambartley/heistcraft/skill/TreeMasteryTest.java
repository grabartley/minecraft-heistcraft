package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.skills.api.SkillData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TreeMasteryTest {

  private static final SkillData DATA = ShippedSkills.data();

  @ParameterizedTest
  @ValueSource(strings = {"ghost", "con", "loud"})
  @DisplayName("a tree is mastered with every skill in it at its last rank")
  void everySkillAtItsLastRank(final String tree) {
    assertTrue(
        TreeMastery.mastered(
            DATA,
            ShippedSkills.id(tree),
            id -> id.getPath().startsWith(tree + "/") ? DATA.skills().get(id).maxRank() : 0));
  }

  @Test
  @DisplayName("one rank short of the last is not mastery")
  void oneRankShort() {
    assertFalse(
        TreeMastery.mastered(
            DATA,
            ShippedSkills.id("ghost"),
            id ->
                DATA.skills().get(id).maxRank()
                    - (id.equals(ShippedSkills.id("ghost/light_feet")) ? 1 : 0)));
  }
}
