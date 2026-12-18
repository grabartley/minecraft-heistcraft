package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;

public record RoomMark(RoomMarkKind kind, BlockPos pos, Optional<LockMetal> metal) {

  public static final Codec<RoomMark> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      RoomMarkKind.CODEC.fieldOf("kind").forGetter(RoomMark::kind),
                      BlockPos.CODEC.fieldOf("pos").forGetter(RoomMark::pos),
                      LockMetal.CODEC.optionalFieldOf("metal").forGetter(RoomMark::metal))
                  .apply(instance, RoomMark::new));

  public static RoomMark of(final RoomMarkKind kind, final BlockPos pos) {
    return new RoomMark(kind, pos.toImmutable(), Optional.empty());
  }

  public static RoomMark locked(
      final RoomMarkKind kind, final BlockPos pos, final Optional<LockMetal> metal) {
    return new RoomMark(kind, pos.toImmutable(), metal);
  }
}
