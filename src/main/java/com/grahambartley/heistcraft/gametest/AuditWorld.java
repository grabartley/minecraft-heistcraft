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
import net.minecraft.world.biome.source.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.biome.source.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.level.UnmodifiableLevelProperties;

public enum AuditWorld {
  OVERWORLD(
      "audit_overworld",
      DimensionTypes.OVERWORLD,
      ChunkGeneratorSettings.OVERWORLD,
      MultiNoiseBiomeSourceParameterLists.OVERWORLD),
  SITE_OVERWORLD(
      "site_overworld",
      DimensionTypes.OVERWORLD,
      ChunkGeneratorSettings.OVERWORLD,
      MultiNoiseBiomeSourceParameterLists.OVERWORLD),
  SITE_NETHER(
      "site_nether",
      DimensionTypes.THE_NETHER,
      ChunkGeneratorSettings.NETHER,
      MultiNoiseBiomeSourceParameterLists.NETHER);

  private final RegistryKey<World> key;
  private final RegistryKey<DimensionType> type;
  private final RegistryKey<ChunkGeneratorSettings> settings;
  private final RegistryKey<MultiNoiseBiomeSourceParameterList> biomes;

  AuditWorld(
      final String name,
      final RegistryKey<DimensionType> type,
      final RegistryKey<ChunkGeneratorSettings> settings,
      final RegistryKey<MultiNoiseBiomeSourceParameterList> biomes) {
    this.key = RegistryKey.of(RegistryKeys.WORLD, Identifier.of(HeistCraft.MOD_ID, name));
    this.type = type;
    this.settings = settings;
    this.biomes = biomes;
  }

  public ServerWorld of(final MinecraftServer server) {
    final ServerWorld existing = server.getWorld(key);
    return existing != null ? existing : create(server);
  }

  public RegistryEntry<ChunkGeneratorSettings> settings(final DynamicRegistryManager registries) {
    return registries.get(RegistryKeys.CHUNK_GENERATOR_SETTINGS).getEntry(settings).orElseThrow();
  }

  public BiomeSource biomes(final DynamicRegistryManager registries) {
    return MultiNoiseBiomeSource.create(
        registries
            .get(RegistryKeys.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
            .getEntry(biomes)
            .orElseThrow());
  }

  private ServerWorld create(final MinecraftServer server) {
    final DynamicRegistryManager registries = server.getRegistryManager();
    final DimensionOptions options =
        new DimensionOptions(
            registries.get(RegistryKeys.DIMENSION_TYPE).getEntry(type).orElseThrow(),
            new NoiseChunkGenerator(biomes(registries), settings(registries)));
    final ServerWorld world =
        new ServerWorld(
            server,
            server.workerExecutor,
            server.session,
            new UnmodifiableLevelProperties(
                server.getSaveProperties(), server.getSaveProperties().getMainWorldProperties()),
            key,
            options,
            WorldGenerationProgressLogger.noSpawnChunks(),
            false,
            server.getOverworld().getSeed(),
            List.of(),
            false,
            server.getOverworld().getRandomSequences());
    server.worlds.put(key, world);
    return world;
  }
}
