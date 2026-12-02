package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.structure.DoorMotion;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorOpenedCriterionTest {

  @ParameterizedTest
  @EnumSource(DoorMotion.class)
  @DisplayName("sliding either way counts as sliding, and nothing else does")
  void matchesOnlyTheMotionsAskedFor(final DoorMotion motion) {
    assertEquals(
        motion.slidesSideways(),
        new DoorOpenedCriterion.Conditions(
                Optional.empty(),
                List.of(DoorMotion.SLIDE_TOWARD_FIRST, DoorMotion.SLIDE_TOWARD_LAST))
            .matches(motion));
  }
}
