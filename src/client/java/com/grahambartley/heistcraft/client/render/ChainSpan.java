package com.grahambartley.heistcraft.client.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public record ChainSpan(Vec3d moving, Vec3d anchor) {

  public static final double SHORTEST_DRAWN = 0.05;

  public double length() {
    return moving.distanceTo(anchor);
  }

  public boolean isDrawn() {
    return length() > SHORTEST_DRAWN;
  }

  public Vec3d direction() {
    return anchor.subtract(moving).normalize();
  }

  public List<Double> links() {
    final List<Double> links = new ArrayList<>();
    double left = length();
    while (left > 0.0) {
      links.add(Math.min(1.0, left));
      left -= 1.0;
    }
    return links;
  }
}
