package com.grahambartley.heistcraft.block;

import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public enum SaloonSwing implements StringIdentifiable {
  RESTING("resting"),
  FORWARD("forward"),
  BACK("back");

  private final String name;

  SaloonSwing(final String name) {
    this.name = name;
  }

  @Override
  public String asString() {
    return name;
  }

  public boolean isOpen() {
    return this != RESTING;
  }

  public static SaloonSwing awayFrom(
      final Direction facing, final Vec3d pusher, final BlockPos door) {
    final Vec3d fromDoor = pusher.subtract(Vec3d.ofCenter(door));
    final Vec3d along = Vec3d.of(facing.getVector());
    return fromDoor.dotProduct(along) > 0 ? BACK : FORWARD;
  }
}
