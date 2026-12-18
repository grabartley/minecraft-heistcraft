package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ColumnPos;

public record VaultClear(String piece, int y) {

  private static final int SPACING = 4;

  public static final Codec<VaultClear> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("piece").forGetter(VaultClear::piece),
                      Codec.INT.fieldOf("y").forGetter(VaultClear::y))
                  .apply(instance, VaultClear::new));

  public boolean appliesTo(final StructurePiece found) {
    return found instanceof PoolStructurePiece && VaultAdoption.isPiece(found, piece);
  }

  public static List<ColumnPos> columns(final BlockBox box) {
    return VaultSiting.samples(box, new ColumnPos(box.getMinX(), box.getMinZ()), SPACING);
  }

  public boolean isClear(final BlockBox box, final VaultSiting.Solid solid) {
    for (final ColumnPos point : columns(box)) {
      for (int up = box.getMinY() + y + 1; up <= box.getMaxY(); up++) {
        if (solid.at(point.x(), up, point.z())) {
          return false;
        }
      }
    }
    return true;
  }
}
