package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;

public record VaultFooting(int y, Block block, int reach) {

  private static final int WIDEST_REACH = 64;
  private static final int[][] CORNERS = {{0, 0}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

  public static final Codec<VaultFooting> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("y").forGetter(VaultFooting::y),
                      Registries.BLOCK.getCodec().fieldOf("block").forGetter(VaultFooting::block),
                      Codec.intRange(0, WIDEST_REACH)
                          .optionalFieldOf("reach", 0)
                          .forGetter(VaultFooting::reach))
                  .apply(instance, VaultFooting::new));

  public boolean standsAt(
      final ChunkGenerator generator,
      final HeightLimitView world,
      final NoiseConfig noise,
      final int x,
      final int z) {
    for (final int[] corner : CORNERS) {
      final int sampleX = x + corner[0] * reach;
      final int sampleZ = z + corner[1] * reach;
      if (!generator.getColumnSample(sampleX, sampleZ, world, noise).getState(y).isOf(block)) {
        return false;
      }
    }
    return true;
  }
}
