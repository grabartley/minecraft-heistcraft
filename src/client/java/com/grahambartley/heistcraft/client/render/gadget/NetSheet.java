package com.grahambartley.heistcraft.client.render.gadget;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@FunctionalInterface
interface NetSheet {

  float OPENS_TICKS = 4.0f;
  double FOLDED = 0.25;
  double OPEN = 0.95;
  double BOWL = 0.45;
  double LOOSE = 0.12;
  double TOP_SHARE = 0.4;
  double SKIRT = 0.22;

  Vec3d at(double across, double along);

  static NetSheet flying(final float age) {
    final double half =
        MathHelper.lerp(MathHelper.clamp(age / OPENS_TICKS, 0.0f, 1.0f), FOLDED, OPEN);
    return (across, along) ->
        new Vec3d(
            across * half, BOWL * half * (across * across + along * along - 1.0), along * half);
  }

  static NetSheet draped(final float width, final float height) {
    final double half = width / 2.0 + LOOSE;
    final double top = height + LOOSE;
    return (across, along) -> {
      final double out = Math.max(Math.abs(across), Math.abs(along));
      if (out <= TOP_SHARE) {
        return new Vec3d(across / TOP_SHARE * half, top, along / TOP_SHARE * half);
      }
      final double down = (out - TOP_SHARE) / (1.0 - TOP_SHARE);
      final double spread = (half + SKIRT * down * down) / out;
      return new Vec3d(across * spread, top * (1.0 - down) + 0.02, along * spread);
    };
  }
}
