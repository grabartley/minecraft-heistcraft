package com.grahambartley.heistcraft.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import net.minecraft.util.Identifier;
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

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("an alarmed lock has its own model, which ships with the mod")
  void alarmedLocksHaveTheirOwnModel(final LockMetal metal) {
    final Identifier model = FittedLockModels.of(metal, true, true);

    assertNotEquals(FittedLockModels.of(metal, true), model);
    assertTrue(
        Files.exists(
            Path.of("src/main/resources/assets/heistcraft/models", model.getPath() + ".json")));
  }

  @Test
  @DisplayName("every metal has both shapes, alarmed or not, and no two share a model")
  void everyMetalHasEveryShape() {
    assertEquals(LockMetal.values().length * 4, Set.copyOf(FittedLockModels.all()).size());
  }
}
