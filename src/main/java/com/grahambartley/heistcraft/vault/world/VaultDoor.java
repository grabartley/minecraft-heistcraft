package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record VaultDoor(String piece, int x, int y, int z, Direction facing, boolean surface) {

  public static final Codec<VaultDoor> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("piece").forGetter(VaultDoor::piece),
                      Codec.INT.fieldOf("x").forGetter(VaultDoor::x),
                      Codec.INT.fieldOf("y").forGetter(VaultDoor::y),
                      Codec.INT.fieldOf("z").forGetter(VaultDoor::z),
                      Direction.CODEC.fieldOf("facing").forGetter(VaultDoor::facing),
                      Codec.BOOL.optionalFieldOf("surface", false).forGetter(VaultDoor::surface))
                  .apply(instance, VaultDoor::new));

  public Optional<VaultThreshold> on(final StructurePiece found) {
    if (!VaultAdoption.isPiece(found, piece) || !(found instanceof PoolStructurePiece pool)) {
      return Optional.empty();
    }
    final BlockPos floor = new BlockPos(x, y, z).rotate(pool.getRotation()).add(pool.getPos());
    return Optional.of(new VaultThreshold(floor, pool.getRotation().rotate(facing)));
  }
}
