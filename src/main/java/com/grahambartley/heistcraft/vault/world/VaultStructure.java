package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryFixedCodec;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructurePiecesList;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.alias.StructurePoolAliasBinding;
import net.minecraft.structure.pool.alias.StructurePoolAliasLookup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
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
    if (!hasItsFooting(context, start) || !isClearOfShunnedBiomes(context, start)) {
      return Optional.empty();
    }
    for (int attempt = 0; attempt < ROTATION_ATTEMPTS; attempt++) {
      final Optional<StructurePosition> whole =
          laidOutAt(context, start)
              .flatMap(position -> onItsGround(context, position))
              .flatMap(position -> whole(context, position));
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
        .filter(position -> isInItsBiome(context, position));
  }

  private static boolean isInItsBiome(final Context context, final StructurePosition position) {
    final BlockPos sample = position.position();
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

  private Optional<StructurePosition> whole(
      final Context context, final StructurePosition position) {
    final StructurePiecesCollector collector = position.generate();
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
            .filter(box -> VaultReach.isReferenced(box, context.chunkPos().x, context.chunkPos().z))
            .isPresent();
    return found >= rules.wards() && open && referenced
        ? Optional.of(new StructurePosition(position.position(), Either.right(collector)))
        : Optional.empty();
  }

  private Optional<StructurePosition> onItsGround(
      final Context context, final StructurePosition position) {
    return rules.ground().isPresent()
        ? rules.ground().get().settle(context, position)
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

  @Override
  public void postPlace(
      final StructureWorldAccess world,
      final StructureAccessor structures,
      final ChunkGenerator generator,
      final Random random,
      final BlockBox chunkBox,
      final ChunkPos chunk,
      final StructurePiecesList pieces) {
    if (rules.cover() > 0) {
      final List<BlockBox> boxes =
          pieces.pieces().stream().map(StructurePiece::getBoundingBox).toList();
      pieces.pieces().stream()
          .filter(VaultAdoption::isVaultRoom)
          .forEach(
              room ->
                  VaultGroundCap.lay(world, chunkBox, room.getBoundingBox(), rules.cover(), boxes));
      VaultLightWell.cut(
          world,
          chunkBox,
          VaultWindows.near(
              pieces.pieces(),
              world.toServerWorld().getStructureTemplateManager(),
              chunkBox.expand(VaultLightWell.DEPTH, 0, VaultLightWell.DEPTH)),
          boxes);
    }
    for (final VaultApproachSpec approach : rules.approaches()) {
      for (final StructurePiece piece : pieces.pieces()) {
        approach
            .on(piece)
            .ifPresent(
                found ->
                    found.lay(
                        world,
                        chunkBox,
                        pieces.pieces().stream().filter(other -> other != piece).toList()));
      }
    }
  }

  @Override
  public BlockBox expandBoxIfShouldAdaptNoise(final BlockBox box) {
    final BlockBox adapted = siteBounds(box);
    return rules.approaches().isEmpty()
        ? adapted
        : adapted.encompass(VaultReach.reachingApproaches(box));
  }

  public BlockBox siteBounds(final BlockBox pieces) {
    return super.expandBoxIfShouldAdaptNoise(pieces);
  }

  @Override
  public StructureType<?> getType() {
    return VaultWorldgen.structureType();
  }
}
