package com.grahambartley.heistcraft.vault.disguise;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PlayerCover(int suspicionTenths, boolean burned) {

  public static final PlayerCover CLEAR = new PlayerCover(0, false);

  public static final Codec<PlayerCover> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("suspicion").forGetter(PlayerCover::suspicionTenths),
                      Codec.BOOL.fieldOf("burned").forGetter(PlayerCover::burned))
                  .apply(instance, PlayerCover::new));

  public PlayerCover {
    suspicionTenths = Math.clamp(suspicionTenths, 0, SuspicionRules.FULL_TENTHS);
  }

  public PlayerCover withSuspicion(final int tenths) {
    return new PlayerCover(tenths, burned);
  }

  public PlayerCover asBurned() {
    return new PlayerCover(SuspicionRules.FULL_TENTHS, true);
  }

  public boolean isClear() {
    return suspicionTenths == 0 && !burned;
  }

  public int suspicion() {
    return SuspicionRules.shown(suspicionTenths);
  }
}
