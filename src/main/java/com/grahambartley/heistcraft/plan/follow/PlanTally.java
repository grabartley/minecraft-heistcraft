package com.grahambartley.heistcraft.plan.follow;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PlanTally(long earnedHundredths, int paid) {

  public static final PlanTally NONE = new PlanTally(0, 0);

  private static final int WHOLE = 100;

  public static final Codec<PlanTally> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("earned").forGetter(PlanTally::earnedHundredths),
                      Codec.INT.fieldOf("paid").forGetter(PlanTally::paid))
                  .apply(instance, PlanTally::new));

  public PlanTally paying(final int take, final int percent) {
    final long earned = earnedHundredths + (long) take * percent;
    return new PlanTally(earned, (int) Math.ceilDiv(earned, WHOLE));
  }
}
