package com.grahambartley.heistcraft.hearing;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Vec3d;
import org.apache.commons.lang3.function.BooleanConsumer;

public final class FaceShotGoal extends Goal {

  private final MobEntity mob;
  private final BooleanSupplier free;
  private final BooleanConsumer readied;

  public FaceShotGoal(
      final MobEntity mob, final BooleanSupplier free, final BooleanConsumer readied) {
    this.mob = mob;
    this.free = free;
    this.readied = readied;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    return mob.getTarget() == null
        && HeardNoises.gunshotWithin(mob, ShotReactions.ANSWER_TICKS).isPresent()
        && free.getAsBoolean();
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void start() {
    mob.getNavigation().stop();
    readied.accept(true);
  }

  @Override
  public void stop() {
    readied.accept(false);
  }

  @Override
  public void tick() {
    HeardNoises.of(mob)
        .map(heard -> Vec3d.ofBottomCenter(heard.pos()))
        .ifPresent(
            at -> mob.getLookControl().lookAt(at.x, at.y + mob.getStandingEyeHeight(), at.z));
  }
}
