package com.grahambartley.heistcraft.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SlideMotion(double from, boolean open, long startTick, double fullTravelTicks) {

  public static final Codec<SlideMotion> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.DOUBLE.fieldOf("from").forGetter(SlideMotion::from),
                      Codec.BOOL.fieldOf("open").forGetter(SlideMotion::open),
                      Codec.LONG.fieldOf("start_tick").forGetter(SlideMotion::startTick),
                      Codec.DOUBLE
                          .fieldOf("full_travel_ticks")
                          .forGetter(SlideMotion::fullTravelTicks))
                  .apply(instance, SlideMotion::new));

  public static final SlideMotion CLOSED = resting(false);

  public SlideMotion {
    from = Math.max(0.0, Math.min(1.0, from));
    fullTravelTicks = Math.max(0.0, fullTravelTicks);
  }

  public static SlideMotion resting(final boolean open) {
    return new SlideMotion(target(open), open, 0L, 0.0);
  }

  public double target() {
    return target(open);
  }

  public double progressAt(final double tick) {
    final double remaining = Math.abs(target() - from);
    if (fullTravelTicks == 0.0 || remaining == 0.0) {
      return target();
    }
    final double moved = Math.max(0.0, tick - startTick) / fullTravelTicks;
    if (moved >= remaining) {
      return target();
    }
    return open ? from + moved : from - moved;
  }

  public boolean settledAt(final double tick) {
    return progressAt(tick) == target();
  }

  public SlideMotion toward(final boolean nextOpen, final long tick, final double nextTravelTicks) {
    return new SlideMotion(progressAt(tick), nextOpen, tick, nextTravelTicks);
  }

  private static double target(final boolean open) {
    return open ? 1.0 : 0.0;
  }
}
