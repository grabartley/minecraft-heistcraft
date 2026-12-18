package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;

public record VaultClear(String piece, int y) {

  public static final Codec<VaultClear> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("piece").forGetter(VaultClear::piece),
                      Codec.INT.fieldOf("y").forGetter(VaultClear::y))
                  .apply(instance, VaultClear::new));

  public Optional<BlockBox> under(final StructurePiece found) {
    if (!VaultAdoption.isPiece(found, piece) || !(found instanceof PoolStructurePiece)) {
      return Optional.empty();
    }
    final BlockBox box = found.getBoundingBox();
    return Optional.of(
        new BlockBox(
            box.getMinX(),
            box.getMinY(),
            box.getMinZ(),
            box.getMaxX(),
            box.getMinY() + y,
            box.getMaxZ()));
  }
}
