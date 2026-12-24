package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.time.GameDays;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Grudge(int value, long waited, boolean golemsTold) {

  public static final int MOST = 200;
  public static final int GOLEMS_ATTACK_AT = 100;
  public static final int FOR_A_CHEST = 25;
  public static final Grudge NONE = new Grudge(0, 0L, false);

  public static final Codec<Grudge> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, MOST).fieldOf("value").forGetter(Grudge::value),
                      Codec.LONG.fieldOf("waited").forGetter(Grudge::waited),
                      Codec.BOOL.fieldOf("golems_told").forGetter(Grudge::golemsTold))
                  .apply(instance, Grudge::new));

  public Grudge plus(final int more) {
    return new Grudge(Math.min(MOST, value + more), waited, golemsTold);
  }

  public Grudge passed(final long ticks, final int fadePerDay) {
    if (isForgiven()) {
      return NONE;
    }
    final long total = waited + ticks;
    final long days = total / GameDays.TICKS_PER_DAY;
    if (days == 0L) {
      return new Grudge(value, total, golemsTold);
    }
    final int left = (int) Math.max(0L, value - days * fadePerDay);
    return left == 0
        ? NONE
        : new Grudge(left, total % GameDays.TICKS_PER_DAY, golemsTold && left >= GOLEMS_ATTACK_AT);
  }

  public Grudge withGolemsTold() {
    return new Grudge(value, waited, true);
  }

  public boolean isForgiven() {
    return value == 0;
  }

  public boolean angersGolems() {
    return value >= GOLEMS_ATTACK_AT;
  }
}
