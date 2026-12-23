package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryFixedCodec;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.alias.StructurePoolAliasBinding;
import net.minecraft.structure.pool.alias.StructurePoolAliasLookup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.heightprovider.HeightProvider;
import net.minecraft.world.gen.structure.DimensionPadding;
import net.minecraft.world.gen.structure.JigsawStructure;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

public final class VaultStructure extends Structure {

  private static final int LARGEST_DISTANCE_FROM_CENTER = 128;
  private static final int DEEPEST_POOL_CHAIN = 20;
  private static final int ROTATION_ATTEMPTS = 8;

  public static final MapCodec<VaultStructure> CODEC =
      RecordCodecBuilder.<VaultStructure>mapCodec(
              instance ->
                  instance
                      .group(
                          configCodecBuilder(instance),
                          RegistryFixedCodec.of(VaultTypes.REGISTRY)
                              .fieldOf("vault")
                              .forGetter(VaultStructure::vault),
                          StructurePool.REGISTRY_CODEC
                              .fieldOf("start_pool")
                              .forGetter(structure -> structure.startPool),
                          Identifier.CODEC
                              .optionalFieldOf("start_jigsaw_name")
                              .forGetter(structure -> structure.startJigsawName),
                          Codec.intRange(0, DEEPEST_POOL_CHAIN)
                              .fieldOf("size")
                              .forGetter(structure -> structure.size),
                          HeightProvider.CODEC
                              .fieldOf("start_height")
                              .forGetter(structure -> structure.startHeight),
                          Codec.BOOL
                              .fieldOf("use_expansion_hack")
                              .forGetter(structure -> structure.useExpansionHack),
                          Heightmap.Type.CODEC
                              .optionalFieldOf("project_start_to_heightmap")
                              .forGetter(structure -> structure.projectStartToHeightmap),
                          Codec.intRange(1, LARGEST_DISTANCE_FROM_CENTER)
                              .fieldOf("max_distance_from_center")
                              .forGetter(structure -> structure.maxDistanceFromCenter),
                          Codec.list(StructurePoolAliasBinding.CODEC)
                              .optionalFieldOf("pool_aliases", List.of())
                              .forGetter(structure -> structure.poolAliases),
                          DimensionPadding.CODEC
                              .optionalFieldOf(
                                  "dimension_padding", JigsawStructure.DEFAULT_DIMENSION_PADDING)
                              .forGetter(structure -> structure.dimensionPadding),
                          StructureLiquidSettings.codec
                              .optionalFieldOf(
                                  "liquid_settings", JigsawStructure.DEFAULT_LIQUID_SETTINGS)
                              .forGetter(structure -> structure.liquidSettings),
                          Codec.INT
                              .optionalFieldOf("biome_offset", 0)
                              .forGetter(structure -> structure.biomeOffset),
                          VaultSiteRules.MAP_CODEC.forGetter(structure -> structure.rules))
                      .apply(instance, VaultStructure::new))
          .validate(VaultStructure::fitsItsReach);

  private final RegistryEntry<VaultType> vault;
  private final RegistryEntry<StructurePool> startPool;
  private final Optional<Identifier> startJigsawName;
  private final int size;
  private final HeightProvider startHeight;
  private final boolean useExpansionHack;
  private final Optional<Heightmap.Type> projectStartToHeightmap;
  private final int maxDistanceFromCenter;
  private final List<StructurePoolAliasBinding> poolAliases;
  private final DimensionPadding dimensionPadding;
  private final StructureLiquidSettings liquidSettings;
  private final int biomeOffset;
  private final VaultSiteRules rules;

  public VaultStructure(
      final Config config,
      final RegistryEntry<VaultType> vault,
      final RegistryEntry<StructurePool> startPool,
      final Optional<Identifier> startJigsawName,
      final int size,
      final HeightProvider startHeight,
      final boolean useExpansionHack,
      final Optional<Heightmap.Type> projectStartToHeightmap,
      final int maxDistanceFromCenter,
      final List<StructurePoolAliasBinding> poolAliases,
      final DimensionPadding dimensionPadding,
      final StructureLiquidSettings liquidSettings,
      final int biomeOffset,
      final VaultSiteRules rules) {
    super(config);
    this.vault = vault;
    this.startPool = startPool;
    this.startJigsawName = startJigsawName;
    this.size = size;
    this.startHeight = startHeight;
    this.useExpansionHack = useExpansionHack;
    this.projectStartToHeightmap = projectStartToHeightmap;
    this.maxDistanceFromCenter = maxDistanceFromCenter;
    this.poolAliases = poolAliases;
    this.dimensionPadding = dimensionPadding;
    this.liquidSettings = liquidSettings;
    this.biomeOffset = biomeOffset;
    this.rules = rules;
  }

  private static DataResult<VaultStructure> fitsItsReach(final VaultStructure structure) {
    final int padding =
        switch (structure.getTerrainAdaptation()) {
          case NONE -> 0;
          case BURY, BEARD_THIN, BEARD_BOX, ENCAPSULATE -> 12;
        };
    return structure.maxDistanceFromCenter + padding > LARGEST_DISTANCE_FROM_CENTER
        ? DataResult.error(() -> "Vault size including terrain adaptation must not exceed 128")
        : DataResult.success(structure);
  }

  public RegistryEntry<VaultType> vault() {
    return vault;
  }

  public RegistryKey<VaultType> vaultKey() {
    return vault.getKey().orElseThrow();
  }

  public List<VaultOpening> openings() {
    return rules.openings();
  }

  public StructureLiquidSettings liquidSettings() {
    return liquidSettings;
  }

  public int reach() {
    return maxDistanceFromCenter;
  }

  @Override
  protected Optional<StructurePosition> getStructurePosition(final Context context) {
    if (!vault.value().generates(ServerConfigHolder.current().vaults())
        || !VaultClearance.isClearOf(rules.avoids(), context)) {
      return Optional.empty();
    }
    final ChunkPos chunk = context.chunkPos();
    final int y =
        startHeight.get(
            context.random(), new HeightContext(context.chunkGenerator(), context.world()));
    final BlockPos start = new BlockPos(chunk.getStartX(), y, chunk.getStartZ());
    if (!isInItsBiome(context, start.up(biomeOffset))
        || !hasItsFooting(context, start)
        || !isClearOfShunnedBiomes(context, start)) {
      return Optional.empty();
    }
    final VaultColumns blocks = VaultColumns.of(context);
    for (int attempt = 0; attempt < ROTATION_ATTEMPTS; attempt++) {
      final Optional<StructurePosition> whole =
          laidOutAt(context, start)
              .flatMap(position -> onItsGround(context, blocks, position))
              .flatMap(position -> whole(context, blocks, position));
      if (whole.isPresent()) {
        return whole;
      }
    }
    return Optional.empty();
  }

  private Optional<StructurePosition> laidOutAt(final Context context, final BlockPos start) {
    return StructurePoolBasedGenerator.generate(
            context,
            startPool,
            startJigsawName,
            size,
            start,
            useExpansionHack,
            projectStartToHeightmap,
            maxDistanceFromCenter,
            StructurePoolAliasLookup.create(poolAliases, start, context.seed()),
            dimensionPadding,
            liquidSettings)
        .map(this::sampledAtBiomeOffset)
        .filter(position -> isInItsBiome(context, position.position()));
  }

  private static boolean isInItsBiome(final Context context, final BlockPos sample) {
    return context
        .biomePredicate()
        .test(
            context
                .chunkGenerator()
                .getBiomeSource()
                .getBiome(
                    BiomeCoords.fromBlock(sample.getX()),
                    BiomeCoords.fromBlock(sample.getY()),
                    BiomeCoords.fromBlock(sample.getZ()),
                    context.noiseConfig().getMultiNoiseSampler()));
  }

  public List<StructurePiece> firstRoll(
      final List<StructurePiece> pieces,
      final DynamicRegistryManager registries,
      final StructureTemplateManager templates,
      final long worldSeed,
      final ChunkPos chunk) {
    return InteriorWorldgen.rolled(
        pieces,
        registries,
        templates,
        liquidSettings,
        vault.value().depositBoxes(),
        InteriorRoll.seed(worldSeed, chunk.toLong(), 0));
  }

  public List<StructurePiece> rolledOrAuthored(
      final List<StructurePiece> authored,
      final DynamicRegistryManager registries,
      final StructureTemplateManager templates,
      final long worldSeed,
      final ChunkPos chunk) {
    try {
      return firstRoll(authored, registries, templates, worldSeed, chunk);
    } catch (final IllegalStateException failed) {
      HeistCraft.LOGGER.warn(
          "Vault at chunk {} keeps its authored rooms because its room pools do not roll: {}",
          chunk,
          failed.getMessage());
      return authored;
    }
  }

  private Optional<StructurePosition> whole(
      final Context context, final VaultColumns blocks, final StructurePosition position) {
    final List<StructurePiece> built =
        rolledOrAuthored(
            position.generate().toList().pieces(),
            context.dynamicRegistryManager(),
            context.structureTemplateManager(),
            context.seed(),
            context.chunkPos());
    final StructurePiecesCollector collector = new StructurePiecesCollector();
    withBasin(built, context.seed(), context.chunkPos()).forEach(collector::addPiece);
    final List<StructurePiece> pieces = collector.toList().pieces();
    final long found = pieces.stream().filter(VaultAdoption::isVaultRoom).count();
    final boolean open =
        rules.openings().stream()
            .allMatch(
                opening ->
                    opening.isOpenAmong(
                        pieces, context.chunkGenerator(), context.world(), context.noiseConfig()));
    final boolean referenced =
        BlockBox.encompass(pieces.stream().map(StructurePiece::getBoundingBox).toList())
            .filter(box -> VaultReach.isGuarded(box, context.chunkPos().x, context.chunkPos().z))
            .isPresent();
    final boolean carried =
        rules.footing().map(footing -> footing.carries(built, blocks)).orElse(true);
    return found >= rules.wards() && open && referenced && carried
        ? Optional.of(new StructurePosition(position.position(), Either.right(collector)))
        : Optional.empty();
  }

  public List<StructurePiece> withBasin(
      final List<StructurePiece> built, final long worldSeed, final ChunkPos start) {
    final List<StructurePiece> pieces = new ArrayList<>();
    rules
        .footing()
        .flatMap(footing -> footing.basinUnder(built, worldSeed ^ start.toLong()))
        .ifPresent(pieces::add);
    pieces.addAll(built);
    return pieces;
  }

  Optional<VaultThreshold> mainDoor(final List<StructurePiece> pieces) {
    return rules.siting().flatMap(siting -> siting.mainDoor(pieces));
  }

  private Optional<StructurePosition> onItsGround(
      final Context context, final VaultColumns blocks, final StructurePosition position) {
    return rules.siting().isPresent()
        ? rules.siting().get().settle(context, blocks, position)
        : Optional.of(position);
  }

  private boolean hasItsFooting(final Context context, final BlockPos centre) {
    return rules
        .footing()
        .map(
            required ->
                required.standsAt(
                    context.chunkGenerator(),
                    context.world(),
                    context.noiseConfig(),
                    centre.getX(),
                    centre.getZ()))
        .orElse(true);
  }

  private boolean isClearOfShunnedBiomes(final Context context, final BlockPos centre) {
    return rules.shuns().map(shun -> shun.isClearAround(context, centre)).orElse(true);
  }

  private StructurePosition sampledAtBiomeOffset(final StructurePosition position) {
    return new StructurePosition(position.position().up(biomeOffset), position.generator());
  }

  public BlockBox siteBounds(final BlockBox pieces) {
    return expandBoxIfShouldAdaptNoise(pieces);
  }

  @Override
  public StructureType<?> getType() {
    return VaultWorldgen.structureType();
  }
}
