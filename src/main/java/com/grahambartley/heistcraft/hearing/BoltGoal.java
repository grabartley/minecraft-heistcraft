package com.grahambartley.heistcraft.hearing;

import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.AxolotlEntity;

public final class BoltGoal extends EscapeDangerGoal {

  private static final int PRIORITY = 1;
  private static final double SPEED = 1.25;

  private BoltGoal(final AnimalEntity animal) {
    super(animal, SPEED);
  }

  public static void giveIfNeeded(final AnimalEntity animal, final GoalSelector goals) {
    if (ShotReaction.of(animal.getClass()) == ShotReaction.BOLT
        && !panicsByGoal(goals)
        && !panicsByBrain(animal)) {
      goals.add(PRIORITY, new BoltGoal(animal));
    }
  }

  @Override
  protected boolean isInDanger() {
    return ShotReactions.isBolting(mob);
  }

  private static boolean panicsByGoal(final GoalSelector goals) {
    return goals.getGoals().stream()
        .map(PrioritizedGoal::getGoal)
        .anyMatch(EscapeDangerGoal.class::isInstance);
  }

  private static boolean panicsByBrain(final AnimalEntity animal) {
    return !(animal instanceof AxolotlEntity)
        && animal
            .getBrain()
            .isMemoryInState(MemoryModuleType.IS_PANICKING, MemoryModuleState.REGISTERED);
  }
}
