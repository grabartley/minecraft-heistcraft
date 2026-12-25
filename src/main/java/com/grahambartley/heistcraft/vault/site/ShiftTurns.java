package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ShiftTurns(long lastAt, int taken) {

  public static final ShiftTurns NONE = new ShiftTurns(-1L, 0);

  public static final Codec<ShiftTurns> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("last_at").forGetter(ShiftTurns::lastAt),
                      Codec.INT.fieldOf("taken").forGetter(ShiftTurns::taken))
                  .apply(instance, ShiftTurns::new));

  public boolean tookPartIn(final long startedAt) {
    return taken > 0 && lastAt == startedAt;
  }

  public ShiftTurns after(final long startedAt) {
    return new ShiftTurns(startedAt, taken + 1);
  }
}
