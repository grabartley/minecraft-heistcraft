package com.grahambartley.heistcraft.vault.enemy;

import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

final class TurnThenWalkControl extends MoveControl {

  static final float STOPS_TO_TURN_DEGREES = 40.0f;
  static final float WALKS_ON_DEGREES = 5.0f;
  private static final float YAW_STARTS_AT_DEGREES = 90.0f;

  private boolean turning;

  TurnThenWalkControl(final MobEntity mob) {
    super(mob);
  }

  boolean isTurning() {
    return turning;
  }

  @Override
  public void tick() {
    final float toward = yawToward();
    final float off = Math.abs(MathHelper.subtractAngles(entity.getYaw(), toward));
    turning =
        state == State.MOVE_TO
            && entity.getTarget() == null
            && off > (turning ? WALKS_ON_DEGREES : STOPS_TO_TURN_DEGREES);
    if (turning) {
      state = State.WAIT;
      entity.setYaw(toward);
      entity.setForwardSpeed(0.0f);
    } else {
      super.tick();
    }
  }

  private float yawToward() {
    return (float)
            Math.toDegrees(MathHelper.atan2(targetZ - entity.getZ(), targetX - entity.getX()))
        - YAW_STARTS_AT_DEGREES;
  }
}
