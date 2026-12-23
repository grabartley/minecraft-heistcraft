package com.grahambartley.heistcraft.gadget;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

final class HarpoonReel {

  static final double SPEED = 0.8;
  static final double WIDEST = 2.0;
  static final double ARRIVES_WITHIN = 1.5;
  static final int LONGEST_TICKS = 60;
  static final int STALLED_TICKS = 10;
  private static final double BARELY_MOVED = 0.05;

  private final Entity load;
  private final Entity shooter;
  private Vec3d last;
  private int pulled;
  private int stalled;

  HarpoonReel(final Entity load, final Entity shooter) {
    this.load = load;
    this.shooter = shooter;
    last = load.getPos();
  }

  static boolean pulls(final double width) {
    return width <= WIDEST;
  }

  static Vec3d step(final Vec3d from, final Vec3d to) {
    final Vec3d way = to.subtract(from);
    return way.length() <= SPEED ? way : way.normalize().multiply(SPEED);
  }

  Entity load() {
    return load;
  }

  boolean pull() {
    if (done()) {
      return false;
    }
    stalled = pulled > 0 && load.getPos().distanceTo(last) < BARELY_MOVED ? stalled + 1 : 0;
    last = load.getPos();
    pulled++;
    final Vec3d step = step(load.getPos(), shooter.getPos());
    if (load instanceof PlayerEntity) {
      load.setVelocity(step);
      load.velocityModified = true;
    } else {
      load.setVelocity(Vec3d.ZERO);
      load.move(MovementType.SELF, step);
    }
    load.fallDistance = 0.0f;
    return true;
  }

  void letGo() {
    load.setVelocity(Vec3d.ZERO);
    load.velocityModified = true;
  }

  private boolean done() {
    return load.isRemoved()
        || !shooter.isAlive()
        || load.getWorld() != shooter.getWorld()
        || load.getPos().distanceTo(shooter.getPos()) <= ARRIVES_WITHIN
        || pulled >= LONGEST_TICKS
        || stalled >= STALLED_TICKS;
  }
}
