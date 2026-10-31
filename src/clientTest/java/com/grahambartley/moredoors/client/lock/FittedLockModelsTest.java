package com.grahambartley.moredoors.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.grahambartley.moredoors.lock.LockMetal;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FittedLockModelsTest {

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a locked lock and an unlocked lock are different shapes in every metal")
  void lockedAndUnlockedDiffer(final LockMetal metal) {
    assertNotEquals(FittedLockModels.of(metal, true), FittedLockModels.of(metal, false));
  }

  @Test
  @DisplayName("every metal has both shapes, and no two share a model")
  void everyMetalHasBothShapes() {
    assertEquals(LockMetal.values().length * 2, Set.copyOf(FittedLockModels.all()).size());
  }
}
