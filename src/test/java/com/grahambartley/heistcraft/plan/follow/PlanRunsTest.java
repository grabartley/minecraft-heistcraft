package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanRunsTest {

  private static final DimensionKey BANK = new DimensionKey(World.OVERWORLD, 7L);
  private static final PlanVisitor ADA = new PlanVisitor(new UUID(0, 9), new UUID(0, 1));

  @Test
  @DisplayName("only a real change marks the save dirty")
  void dirtyOnChange() {
    final PlanRuns runs = new PlanRuns();

    runs.change(book -> book.forget(BANK));
    assertFalse(runs.isDirty());

    runs.change(book -> book.enter(BANK, ADA));
    assertTrue(runs.isDirty());
  }

  @Test
  @DisplayName("a visit is still known after a restart")
  void saved() {
    final PlanRuns runs = new PlanRuns();
    runs.change(book -> book.enter(BANK, ADA));

    final PlanRuns read =
        PlanRuns.read(
            runs.writeNbt(new NbtCompound(), DynamicRegistryManager.EMPTY),
            DynamicRegistryManager.EMPTY);

    assertEquals(runs.book().visitsTo(BANK), read.book().visitsTo(BANK));
    assertEquals(Set.of(BANK), read.book().sites());
  }

  @Test
  @DisplayName("a broken save starts an empty book")
  void brokenSave() {
    final NbtCompound broken = new NbtCompound();
    broken.putString("book", "nonsense");

    assertTrue(PlanRuns.read(broken, DynamicRegistryManager.EMPTY).book().sites().isEmpty());
  }
}
