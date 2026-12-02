package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.structure.Structure.Context;

public record VaultBiomeShun(List<RegistryKey<Biome>> biomes, int reach) {

  private static final int WIDEST_REACH = 128;
  private static final int STEP = 16;

  public static final Codec<VaultBiomeShun> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      RegistryKey.createCodec(RegistryKeys.BIOME)
                          .listOf()
                          .fieldOf("biomes")
                          .forGetter(VaultBiomeShun::biomes),
                      Codec.intRange(0, WIDEST_REACH)
                          .fieldOf("reach")
                          .forGetter(VaultBiomeShun::reach))
                  .apply(instance, VaultBiomeShun::new));

  static List<int[]> columnsAround(final int x, final int z, final int reach) {
    final List<int[]> columns = new ArrayList<>();
    for (int dx = -reach; dx <= reach; dx += STEP) {
      for (int dz = -reach; dz <= reach; dz += STEP) {
        columns.add(new int[] {x + dx, z + dz});
      }
    }
    return columns;
  }

  boolean isClearAround(final Context context, final BlockPos centre) {
    return columnsAround(centre.getX(), centre.getZ(), reach).stream()
        .noneMatch(column -> isShunned(context, column, centre.getY()));
  }

  private boolean isShunned(final Context context, final int[] column, final int y) {
    return biomes.stream()
        .anyMatch(
            context
                    .chunkGenerator()
                    .getBiomeSource()
                    .getBiome(
                        BiomeCoords.fromBlock(column[0]),
                        BiomeCoords.fromBlock(y),
                        BiomeCoords.fromBlock(column[1]),
                        context.noiseConfig().getMultiNoiseSampler())
                ::matchesKey);
  }
}
