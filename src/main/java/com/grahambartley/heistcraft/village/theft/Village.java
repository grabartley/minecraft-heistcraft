package com.grahambartley.heistcraft.village.theft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;

public record Village(long key, BlockBox bounds) {

  public static final double REACH = 32.0;

  public static final Codec<Village> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("key").forGetter(Village::key),
                      BlockBox.CODEC.fieldOf("bounds").forGetter(Village::bounds))
                  .apply(instance, Village::new));

  public static Optional<Village> at(final ServerWorld world, final BlockPos pos) {
    final StructureStart start =
        world.getStructureAccessor().getStructureContaining(pos, StructureTags.VILLAGE);
    return BlockBox.encompass(
            start.getChildren().stream().map(StructurePiece::getBoundingBox).toList())
        .map(bounds -> new Village(start.getPos().toLong(), bounds));
  }

  public double distanceTo(final Position pos) {
    return Math.sqrt(
        MathHelper.square(outside(pos.getX(), bounds.getMinX(), bounds.getMaxX()))
            + MathHelper.square(outside(pos.getY(), bounds.getMinY(), bounds.getMaxY()))
            + MathHelper.square(outside(pos.getZ(), bounds.getMinZ(), bounds.getMaxZ())));
  }

  public boolean owns(final Position pos) {
    return distanceTo(pos) <= REACH;
  }

  public Box reach() {
    return Box.from(bounds).expand(REACH);
  }

  private static double outside(final double at, final int min, final int max) {
    return Math.max(0.0, Math.max(min - at, at - (max + 1)));
  }
}
