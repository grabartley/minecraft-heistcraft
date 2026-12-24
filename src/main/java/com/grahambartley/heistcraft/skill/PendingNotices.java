package com.grahambartley.heistcraft.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PendingNotices(int experience, boolean point, int delay) {

  public static final PendingNotices NONE = new PendingNotices(0, false, 0);
  public static final int RESPAWN_TICKS = 20;
  public static final int READING_TICKS = 60;

  public static final Codec<PendingNotices> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("experience").forGetter(PendingNotices::experience),
                      Codec.BOOL.fieldOf("point").forGetter(PendingNotices::point),
                      Codec.INT.fieldOf("delay").forGetter(PendingNotices::delay))
                  .apply(instance, PendingNotices::new));

  public PendingNotices withPoint() {
    return new PendingNotices(experience, true, delay);
  }

  public PendingNotices withExperience(final int paid) {
    return new PendingNotices(experience + paid, point, delay);
  }

  public PendingNotices held(final int ticks) {
    return new PendingNotices(experience, point, Math.max(delay, ticks));
  }

  public PendingNotices waited() {
    return new PendingNotices(experience, point, Math.max(0, delay - 1));
  }

  public PendingNotices experienceShown() {
    return new PendingNotices(0, point, READING_TICKS);
  }

  public boolean isEmpty() {
    return experience == 0 && !point;
  }

  public boolean ready() {
    return delay == 0;
  }
}
