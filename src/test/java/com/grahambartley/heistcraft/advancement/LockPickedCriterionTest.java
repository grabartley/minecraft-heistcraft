package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockPickedCriterionTest {

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("naming a metal asks for that metal, and naming none takes any")
  void matchesTheMetalAskedFor(final LockMetal metal) {
    assertEquals(
        metal == LockMetal.IRON,
        new LockPickedCriterion.Conditions(Optional.empty(), Optional.of(LockMetal.IRON))
            .matches(metal));
    assertTrue(
        new LockPickedCriterion.Conditions(Optional.empty(), Optional.empty()).matches(metal));
  }
}
