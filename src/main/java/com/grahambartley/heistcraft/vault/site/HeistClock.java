package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record HeistClock(
    long ticks,
    long seenAt,
    boolean stopped,
    boolean alarmed,
    boolean coverBlown,
    boolean prizeTaken) {

  public static final long PAUSED = -1L;

  public static final Codec<HeistClock> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("ticks").forGetter(HeistClock::ticks),
                      Codec.LONG.fieldOf("seen_at").forGetter(HeistClock::seenAt),
                      Codec.BOOL.fieldOf("stopped").forGetter(HeistClock::stopped),
                      Codec.BOOL.fieldOf("alarmed").forGetter(HeistClock::alarmed),
                      Codec.BOOL.fieldOf("cover_blown").forGetter(HeistClock::coverBlown),
                      Codec.BOOL.fieldOf("prize_taken").forGetter(HeistClock::prizeTaken))
                  .apply(instance, HeistClock::new));

  public static HeistClock started(final long now, final boolean online) {
    return new HeistClock(0L, online ? now : PAUSED, false, false, false, false);
  }

  public boolean running() {
    return !stopped && seenAt != PAUSED;
  }

  public HeistClock countedTo(final long now, final boolean online) {
    if (stopped || !online) {
      return running() ? timed(ticks, PAUSED, false) : this;
    }
    return timed(running() ? ticks + Math.max(0L, now - seenAt) : ticks, now, false);
  }

  public HeistClock pausedAt(final long now) {
    return running() ? timed(countedTo(now, true).ticks, PAUSED, false) : this;
  }

  public HeistClock stoppedAt(final long now) {
    return stopped ? this : timed(pausedAt(now).ticks, PAUSED, true);
  }

  public HeistClock withAlarm() {
    return running() ? new HeistClock(ticks, seenAt, stopped, true, coverBlown, prizeTaken) : this;
  }

  public HeistClock withCoverBlown() {
    return running() ? new HeistClock(ticks, seenAt, stopped, alarmed, true, prizeTaken) : this;
  }

  public HeistClock withPrizeTaken() {
    return new HeistClock(ticks, seenAt, stopped, alarmed, coverBlown, true);
  }

  private HeistClock timed(final long counted, final long at, final boolean stop) {
    return new HeistClock(counted, at, stop, alarmed, coverBlown, prizeTaken);
  }
}
