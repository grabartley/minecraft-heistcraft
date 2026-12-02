package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockRecipes;
import java.util.List;

public final class AlarmLockExamples {

  private AlarmLockExamples() {}

  public static List<CraftingExample> forEveryMetal(final ExampleStacks stacks) {
    return LockMetal.softestFirst().stream()
        .map(
            metal ->
                new CraftingExample(
                    SyntheticRecipeIds.of(LockRecipes.ALARM_LOCK_NAME, metal.metal()),
                    List.of(
                        List.of(stacks.of(LockItems.lock(metal))),
                        List.of(stacks.of(LockItems.alarmTumbler()))),
                    stacks.alarmed(LockItems.lock(metal))))
        .toList();
  }
}
