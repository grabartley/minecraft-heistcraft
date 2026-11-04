package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.animation.DoorTravelTime;
import com.grahambartley.moredoors.animation.MotionClip;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SidedMotion(SlideMotion motion, boolean forward) {

  public static final Codec<SidedMotion> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      SlideMotion.CODEC.fieldOf("motion").forGetter(SidedMotion::motion),
                      Codec.BOOL.fieldOf("forward").forGetter(SidedMotion::forward))
                  .apply(instance, SidedMotion::new));

  public static final SidedMotion SHUT = new SidedMotion(SlideMotion.CLOSED, true);

  public SidedMotion toward(
      final boolean open, final boolean towardForward, final long tick, final MotionClip clip) {
    return new SidedMotion(
        motion.toward(open, tick, DoorTravelTime.ticks(clip)), open ? towardForward : forward);
  }

  public double signedAmountAt(final MotionClip clip, final double tick) {
    final double shown = clip.amountAt(motion.progressAt(tick));
    return forward ? shown : -shown;
  }
}
