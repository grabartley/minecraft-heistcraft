package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AlarmLockExamplesTest {

  private final RecordingExampleStacks stacks = new RecordingExampleStacks();

  @BeforeAll
  static void registerLockItems() {
    TestLocks.registerUnbound();
  }

  @Test
  @DisplayName("every metal shows a lock and a tumbler making the alarmed lock")
  void everyMetalHasAnExample() {
    final List<CraftingExample> examples = AlarmLockExamples.forEveryMetal(stacks);

    assertEquals(LockMetal.values().length, examples.size());
    assertEquals(
        examples.size(),
        new HashSet<>(examples.stream().map(CraftingExample::id).collect(Collectors.toList()))
            .size());
    final CraftingExample iron = examples.get(LockMetal.IRON.ordinal());
    assertSame(stacks.of(LockItems.lock(LockMetal.IRON)), iron.inputs().get(0).get(0));
    assertSame(stacks.of(LockItems.alarmTumbler()), iron.inputs().get(1).get(0));
    assertSame(stacks.alarmed(LockItems.lock(LockMetal.IRON)), iron.output());
  }
}
