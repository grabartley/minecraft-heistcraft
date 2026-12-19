package com.grahambartley.heistcraft.vault.roll;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public record RoomPick(int variant, List<BlockPos> cleared) {

  public static final Codec<RoomPick> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("variant").forGetter(RoomPick::variant),
                      BlockPos.CODEC.listOf().fieldOf("cleared").forGetter(RoomPick::cleared))
                  .apply(instance, RoomPick::new));

  public RoomPick {
    cleared = List.copyOf(cleared);
  }
}
