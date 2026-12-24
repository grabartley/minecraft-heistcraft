package com.grahambartley.heistcraft.vault.result;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record HeistBonus(BonusKind kind, int percent, int emeralds) {

  private static final int WHOLE = 100;

  public static final Codec<HeistBonus> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BonusKind.CODEC.fieldOf("kind").forGetter(HeistBonus::kind),
                      Codec.INT.fieldOf("percent").forGetter(HeistBonus::percent),
                      Codec.INT.fieldOf("emeralds").forGetter(HeistBonus::emeralds))
                  .apply(instance, HeistBonus::new));

  public static HeistBonus on(final int taken, final BonusKind kind, final int percent) {
    return new HeistBonus(
        kind, percent, Math.toIntExact(((long) taken * percent + WHOLE / 2) / WHOLE));
  }
}
