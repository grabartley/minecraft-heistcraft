package com.grahambartley.heistcraft.explosive;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public record ExplosiveCloud(Kind kind, Vec3d center, long expiresAt, @Nullable UUID owner) {

  public static final double RADIUS = 4.0;

  public enum Kind {
    SMOKE(400),
    SLEEP_GAS(100);

    private final int ticks;

    Kind(final int ticks) {
      this.ticks = ticks;
    }

    public int ticks() {
      return ticks;
    }
  }

  public ExplosiveCloud {
    Objects.requireNonNull(kind, "kind");
    Objects.requireNonNull(center, "center");
  }

  public static ExplosiveCloud opened(
      final Kind kind, final Vec3d center, final long now, @Nullable final UUID owner) {
    return new ExplosiveCloud(kind, center, now + kind.ticks(), owner);
  }

  public boolean expired(final long now) {
    return now >= expiresAt;
  }

  public boolean holds(final Vec3d point) {
    return center.squaredDistanceTo(point) <= RADIUS * RADIUS;
  }

  public boolean hides(final Vec3d from, final Vec3d to) {
    if (kind != Kind.SMOKE) {
      return false;
    }
    if (holds(from) || holds(to)) {
      return true;
    }
    final Vec3d line = to.subtract(from);
    final double length = line.lengthSquared();
    if (length == 0.0) {
      return false;
    }
    final double along = Math.clamp(center.subtract(from).dotProduct(line) / length, 0.0, 1.0);
    return holds(from.add(line.multiply(along)));
  }

  public Box bounds() {
    return new Box(center, center).expand(RADIUS);
  }
}
