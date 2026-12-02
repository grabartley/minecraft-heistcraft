package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.WorldGenerationProgressLogger;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.biome.source.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionTypes;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.level.UnmodifiableLevelProperties;

public final class AuditOverworld {

  private static final RegistryKey<World> KEY =
      RegistryKey.of(RegistryKeys.WORLD, Identifier.of(HeistCraft.MOD_ID, "audit_overworld"));

  private AuditOverworld() {}

  public static ServerWorld of(final MinecraftServer server) {
    final ServerWorld existing = server.getWorld(KEY);
    return existing != null ? existing : create(server);
  }

  public static RegistryEntry<ChunkGeneratorSettings> settings(
      final DynamicRegistryManager registries) {
    return registries
        .get(RegistryKeys.CHUNK_GENERATOR_SETTINGS)
        .getEntry(ChunkGeneratorSettings.OVERWORLD)
        .orElseThrow();
  }

  public static BiomeSource biomes(final DynamicRegistryManager registries) {
    return MultiNoiseBiomeSource.create(
        registries
            .get(RegistryKeys.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
            .getEntry(MultiNoiseBiomeSourceParameterLists.OVERWORLD)
            .orElseThrow());
  }

  private static ServerWorld create(final MinecraftServer server) {
    final DynamicRegistryManager registries = server.getRegistryManager();
    final RegistryEntry<ChunkGeneratorSettings> settings = settings(registries);
    final BiomeSource biomes = biomes(registries);
    final DimensionOptions options =
        new DimensionOptions(
            registries
                .get(RegistryKeys.DIMENSION_TYPE)
                .getEntry(DimensionTypes.OVERWORLD)
                .orElseThrow(),
            new NoiseChunkGenerator(biomes, settings));
    final ServerWorld world =
        new ServerWorld(
            server,
            server.workerExecutor,
            server.session,
            new UnmodifiableLevelProperties(
                server.getSaveProperties(), server.getSaveProperties().getMainWorldProperties()),
            KEY,
            options,
            WorldGenerationProgressLogger.noSpawnChunks(),
            false,
            server.getOverworld().getSeed(),
            List.of(),
            false,
            server.getOverworld().getRandomSequences());
    server.worlds.put(KEY, world);
    return world;
  }
}
