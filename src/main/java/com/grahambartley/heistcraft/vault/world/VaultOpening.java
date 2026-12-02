package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;

public record VaultOpening(String piece, Block block, Optional<Integer> y, int rise) {

  public static final Codec<VaultOpening> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("piece").forGetter(VaultOpening::piece),
                      Registries.BLOCK.getCodec().fieldOf("block").forGetter(VaultOpening::block),
                      Codec.INT.optionalFieldOf("y").forGetter(VaultOpening::y),
                      Codec.INT.optionalFieldOf("rise", 0).forGetter(VaultOpening::rise))
                  .apply(instance, VaultOpening::new));

  public boolean isOpenAmong(
      final List<StructurePiece> pieces,
      final ChunkGenerator generator,
      final HeightLimitView world,
      final NoiseConfig noise) {
    return pieces.stream()
        .filter(candidate -> VaultAdoption.isPiece(candidate, piece))
        .anyMatch(found -> isOpenAt(found, generator, world, noise));
  }

  public BlockPos sampleOf(final StructurePiece found) {
    final BlockPos centre = found.getBoundingBox().getCenter();
    return new BlockPos(
        centre.getX(), y.orElse(found.getBoundingBox().getMinY() + rise), centre.getZ());
  }

  private boolean isOpenAt(
      final StructurePiece found,
      final ChunkGenerator generator,
      final HeightLimitView world,
      final NoiseConfig noise) {
    final BlockPos sample = sampleOf(found);
    return generator
        .getColumnSample(sample.getX(), sample.getZ(), world, noise)
        .getState(sample.getY())
        .isOf(block);
  }
}
