package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record VaultApproachSpec(String piece, int x, int y, int z, Direction facing) {

  public static final Codec<VaultApproachSpec> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("piece").forGetter(VaultApproachSpec::piece),
                      Codec.INT.fieldOf("x").forGetter(VaultApproachSpec::x),
                      Codec.INT.fieldOf("y").forGetter(VaultApproachSpec::y),
                      Codec.INT.fieldOf("z").forGetter(VaultApproachSpec::z),
                      Direction.CODEC.fieldOf("facing").forGetter(VaultApproachSpec::facing))
                  .apply(instance, VaultApproachSpec::new));

  public Optional<VaultApproach> on(final StructurePiece found) {
    if (!VaultAdoption.isPiece(found, piece) || !(found instanceof PoolStructurePiece pool)) {
      return Optional.empty();
    }
    final BlockPos floor = new BlockPos(x, y, z).rotate(pool.getRotation()).add(pool.getPos());
    return Optional.of(new VaultApproach(floor, pool.getRotation().rotate(facing)));
  }
}
