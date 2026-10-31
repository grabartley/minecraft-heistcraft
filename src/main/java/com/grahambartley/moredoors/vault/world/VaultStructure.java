package com.grahambartley.moredoors.vault.world;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.vault.VaultType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.alias.StructurePoolAliasLookup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.heightprovider.HeightProvider;
import net.minecraft.world.gen.structure.DimensionPadding;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

public final class VaultStructure extends Structure {

  private static final int MAX_DISTANCE_FROM_CENTER = 116;

  public static final MapCodec<VaultStructure> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      configCodecBuilder(instance),
                      VaultType.CODEC.fieldOf("vault").forGetter(structure -> structure.vault),
                      StructurePool.REGISTRY_CODEC
                          .fieldOf("start_pool")
                          .forGetter(structure -> structure.startPool),
                      Codec.intRange(1, 7).fieldOf("size").forGetter(structure -> structure.size),
                      HeightProvider.CODEC
                          .fieldOf("start_height")
                          .forGetter(structure -> structure.startHeight),
                      Heightmap.Type.CODEC
                          .optionalFieldOf("project_start_to_heightmap")
                          .forGetter(structure -> structure.projectStart))
                  .apply(instance, VaultStructure::new));

  private final VaultType vault;
  private final RegistryEntry<StructurePool> startPool;
  private final int size;
  private final HeightProvider startHeight;
  private final Optional<Heightmap.Type> projectStart;

  public VaultStructure(
      final Config config,
      final VaultType vault,
      final RegistryEntry<StructurePool> startPool,
      final int size,
      final HeightProvider startHeight,
      final Optional<Heightmap.Type> projectStart) {
    super(config);
    this.vault = vault;
    this.startPool = startPool;
    this.size = size;
    this.startHeight = startHeight;
    this.projectStart = projectStart;
  }

  public VaultType vault() {
    return vault;
  }

  @Override
  protected Optional<StructurePosition> getStructurePosition(final Context context) {
    if (!vault.generates(ServerConfigHolder.current().vaults())) {
      return Optional.empty();
    }
    final ChunkPos chunk = context.chunkPos();
    final int y =
        startHeight.get(
            context.random(),
            new net.minecraft.world.gen.HeightContext(context.chunkGenerator(), context.world()));
    return StructurePoolBasedGenerator.generate(
        context,
        startPool,
        Optional.<Identifier>empty(),
        size,
        new BlockPos(chunk.getStartX(), y, chunk.getStartZ()),
        false,
        projectStart,
        MAX_DISTANCE_FROM_CENTER,
        StructurePoolAliasLookup.EMPTY,
        DimensionPadding.NONE,
        StructureLiquidSettings.IGNORE_WATERLOGGING);
  }

  @Override
  public StructureType<?> getType() {
    return VaultWorldgen.structureType();
  }
}
