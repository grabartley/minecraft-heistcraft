package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorMilestoneCriterionTest {

  @ParameterizedTest
  @EnumSource(DoorMilestone.class)
  @DisplayName("a milestone counts only for the conditions that name it")
  void matchesItsOwnMilestone(final DoorMilestone milestone) {
    for (final DoorMilestone wanted : DoorMilestone.values()) {
      assertEquals(
          wanted == milestone,
          new DoorMilestoneCriterion.Conditions(Optional.empty(), wanted).matches(milestone));
    }
  }

  @ParameterizedTest
  @EnumSource(DoorMilestone.class)
  @DisplayName("every milestone has the name its JSON refers to it by")
  void everyMilestoneDecodesFromItsName(final DoorMilestone milestone) {
    assertTrue(
        DoorMilestone.CODEC
            .parse(
                com.mojang.serialization.JsonOps.INSTANCE,
                new com.google.gson.JsonPrimitive(milestone.asString()))
            .result()
            .filter(milestone::equals)
            .isPresent());
  }
}
