package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record VaultShift(long armed, long alarm) {

  public static final VaultShift FIRST = new VaultShift(0L, 0L);

  public static final Codec<VaultShift> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("armed").forGetter(VaultShift::armed),
                      Codec.LONG.fieldOf("alarm").forGetter(VaultShift::alarm))
                  .apply(instance, VaultShift::new));

  public VaultShift nextArming() {
    return new VaultShift(armed + 1L, alarm);
  }

  public VaultShift nextAlarm() {
    return new VaultShift(armed, alarm + 1L);
  }
}
