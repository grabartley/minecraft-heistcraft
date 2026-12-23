package com.grahambartley.heistcraft.jam;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public record JamField(BlockPos centre, long until) {

  public static final int RADIUS = 6;
  private static final int POWER_CARRIES = 2;

  public static final Codec<JamField> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BlockPos.CODEC.fieldOf("centre").forGetter(JamField::centre),
                      Codec.LONG.fieldOf("until").forGetter(JamField::until))
                  .apply(instance, JamField::new));

  public JamField {
    centre = centre.toImmutable();
  }

  public boolean covers(final BlockPos pos) {
    return centre.getSquaredDistance(pos) <= RADIUS * RADIUS;
  }

  public boolean active(final long now) {
    return now < until;
  }

  public BlockBox box() {
    return new BlockBox(centre).expand(RADIUS);
  }

  public BlockBox boxItFeeds() {
    return box().expand(POWER_CARRIES);
  }
}
