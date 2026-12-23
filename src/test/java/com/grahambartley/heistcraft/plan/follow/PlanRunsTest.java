package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanRunsTest {

  private static final UUID ADA = new UUID(0, 1);

  @Test
  @DisplayName("only a real change marks the save dirty")
  void dirtyOnChange() {
    final PlanRuns runs = new PlanRuns();

    runs.change(book -> book.collect(ADA));
    assertFalse(runs.isDirty());

    runs.change(book -> book.owe(ADA, 2));
    assertTrue(runs.isDirty());
  }

  @Test
  @DisplayName("a debt is still owed after a restart")
  void saved() {
    final PlanRuns runs = new PlanRuns();
    runs.change(book -> book.owe(ADA, 2));

    final PlanRuns read =
        PlanRuns.read(
            runs.writeNbt(new NbtCompound(), DynamicRegistryManager.EMPTY),
            DynamicRegistryManager.EMPTY);

    assertEquals(2, read.book().collect(ADA));
  }

  @Test
  @DisplayName("a broken save starts an empty book")
  void brokenSave() {
    final NbtCompound broken = new NbtCompound();
    broken.putString("book", "nonsense");

    assertTrue(PlanRuns.read(broken, DynamicRegistryManager.EMPTY).book().sites().isEmpty());
  }
}
