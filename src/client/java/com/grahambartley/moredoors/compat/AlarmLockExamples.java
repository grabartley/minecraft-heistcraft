package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockRecipes;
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
