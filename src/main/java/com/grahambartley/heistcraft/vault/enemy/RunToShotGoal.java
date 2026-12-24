package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.Approach;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class RunToShotGoal extends GuardErrandGoal {

  private static final double RUN_TIMES_WALK = 1.3;
  static final double SPEED = WalkToNoiseGoal.SPEED * Math.sqrt(RUN_TIMES_WALK);

  private final WalkToNoiseGoal noises;
  private final Approach approach = new Approach();

  public RunToShotGoal(final CountingOrderEntity mob, final WalkToNoiseGoal noises) {
    super(mob, SPEED);
    this.noises = noises;
  }

  @Override
  protected Optional<BlockPos> destination() {
    final Optional<HeardNoise> shot = shot();
    if (shot.filter(this::hasReached).isPresent()) {
      HeardNoises.forget(mob);
      return Optional.empty();
    }
    return shot.map(this::placeOf);
  }

  @Override
  public void start() {
    approach.reset();
    super.start();
  }

  @Override
  public void tick() {
    if (mob.isOnGround() && mob.getNavigation().isIdle()) {
      runOnOrGiveUp();
    } else {
      super.tick();
    }
  }

  private void runOnOrGiveUp() {
    final double left = Math.sqrt(mob.squaredDistanceTo(Vec3d.ofBottomCenter(bound())));
    if (approach.isStuck(bound(), left)) {
      shot().ifPresent(noises::ignore);
      HeardNoises.forget(mob);
    } else {
      setOff();
    }
  }

  private Optional<HeardNoise> shot() {
    return HeardNoises.of(mob).filter(HeardNoise::gunshot);
  }
}
