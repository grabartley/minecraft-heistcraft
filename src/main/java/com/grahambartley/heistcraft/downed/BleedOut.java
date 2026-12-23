package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Uuids;

public record BleedOut(int left, int total, DimensionKey ward, Optional<UUID> attacker) {

  public static final int TICKS = 600;
  public static final int MUSCLE_TICKS = 900;
  static final int SETTLING_TICKS = 10;

  public static final Codec<BleedOut> CODEC =
      RecordCodecBuilder.create(
          fields ->
              fields
                  .group(
                      Codec.INT.fieldOf("left").forGetter(BleedOut::left),
                      Codec.INT.fieldOf("total").forGetter(BleedOut::total),
                      DimensionKey.CODEC.fieldOf("ward").forGetter(BleedOut::ward),
                      Uuids.CODEC.optionalFieldOf("attacker").forGetter(BleedOut::attacker))
                  .apply(fields, BleedOut::new));

  public static BleedOut start(
      final boolean muscle, final DimensionKey ward, final Optional<UUID> attacker) {
    final int total = muscle ? MUSCLE_TICKS : TICKS;
    return new BleedOut(total, total, ward, attacker);
  }

  public BleedOut next() {
    return new BleedOut(Math.max(0, left - 1), total, ward, attacker);
  }

  public boolean over() {
    return left <= 0;
  }

  public boolean settling() {
    return total - left < SETTLING_TICKS;
  }
}
