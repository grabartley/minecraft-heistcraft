package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.VaultAdoption;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import com.grahambartley.heistcraft.vault.world.VaultThreshold;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiecesList;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.alias.StructurePoolAliasLookup;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.structure.DimensionPadding;
import net.minecraft.world.gen.structure.Structure;

public final class VaultStructureRig {

  private static final int CHAIN = 20;
  private static final int REACH = 128;
  private static final int MOST_SEEDS = 256;
  private static final int CHUNK_SIZE = 16;

  private final ServerWorld world;
  private final Structure structure;
  private final StructureStart start;
  private final List<ChunkPos> chunks = new ArrayList<>();

  private VaultStructureRig(
      final ServerWorld world, final Structure structure, final StructureStart start) {
    this.world = world;
    this.structure = structure;
    this.start = start;
  }

  public static Structure structure(final ServerWorld world, final String name) {
    return world
        .getRegistryManager()
        .get(RegistryKeys.STRUCTURE)
        .get(Identifier.of(HeistCraft.MOD_ID, name));
  }

  public static StructurePiecesList layout(
      final ServerWorld world,
      final String pool,
      final ChunkPos chunk,
      final long seed,
      final int reach) {
    return pieces(world, pool, chunk, 150, seed, reach);
  }

  static long seedTurned(
      final ServerWorld world,
      final String pool,
      final ChunkPos chunk,
      final BlockRotation rotation) {
    for (long seed = 0; seed < MOST_SEEDS; seed++) {
      if (layout(world, pool, chunk, seed, 1).pieces().getFirst().getRotation() == rotation) {
        return seed;
      }
    }
    throw new IllegalStateException("No seed turns " + pool + " to " + rotation);
  }

  public static VaultStructureRig build(
      final ServerWorld world,
      final String name,
      final String pool,
      final ChunkPos chunk,
      final int y,
      final long seed) {
    final Structure structure = structure(world, name);
    final StructurePiecesList pieces =
        rolled(world, structure, pieces(world, pool, chunk, y, seed, REACH), chunk);
    final VaultStructureRig rig =
        new VaultStructureRig(world, structure, new StructureStart(structure, chunk, 0, pieces));
    rig.placeEveryChunk();
    return rig;
  }

  private static StructurePiecesList pieces(
      final ServerWorld world,
      final String pool,
      final ChunkPos chunk,
      final int y,
      final long seed,
      final int reach) {
    final DynamicRegistryManager registries = world.getRegistryManager();
    final ServerChunkManager manager = world.getChunkManager();
    final RegistryEntry<StructurePool> startPool =
        registries
            .get(RegistryKeys.TEMPLATE_POOL)
            .getEntry(Identifier.of(HeistCraft.MOD_ID, pool))
            .orElseThrow(() -> new IllegalStateException("No pool " + pool));
    final BlockPos origin = new BlockPos(chunk.getStartX(), y, chunk.getStartZ());
    final Structure.Context context =
        new Structure.Context(
            registries,
            manager.getChunkGenerator(),
            manager.getChunkGenerator().getBiomeSource(),
            manager.getNoiseConfig(),
            world.getStructureTemplateManager(),
            seed,
            chunk,
            world,
            biome -> true);
    return StructurePoolBasedGenerator.generate(
            context,
            startPool,
            Optional.empty(),
            CHAIN,
            origin,
            false,
            Optional.empty(),
            reach,
            StructurePoolAliasLookup.EMPTY,
            DimensionPadding.NONE,
            StructureLiquidSettings.APPLY_WATERLOGGING)
        .orElseThrow(() -> new IllegalStateException("Nothing generated for " + pool))
        .generate()
        .toList();
  }

  private static StructurePiecesList rolled(
      final ServerWorld world,
      final Structure structure,
      final StructurePiecesList pieces,
      final ChunkPos chunk) {
    if (!(structure instanceof VaultStructure vault)) {
      return pieces;
    }
    return new StructurePiecesList(
        vault.firstRoll(
            pieces.pieces(),
            world.getRegistryManager(),
            world.getStructureTemplateManager(),
            world.getSeed(),
            chunk));
  }

  public static VaultStructureRig around(
      final ServerWorld world, final Structure structure, final StructureStart start) {
    final VaultStructureRig rig = new VaultStructureRig(world, structure, start);
    rig.placeEveryChunk();
    return rig;
  }

  public static List<BlockPos> layGroundOutside(
      final ServerWorld world, final VaultThreshold door) {
    final BlockPos step = door.floor().offset(door.out());
    final List<BlockPos> ground =
        BlockPos.stream(step.add(-1, 0, -1), step.add(1, 0, 1))
            .filter(pos -> world.getBlockState(pos).isAir())
            .map(BlockPos::toImmutable)
            .toList();
    ground.forEach(
        pos ->
            world.setBlockState(
                pos, Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE));
    return ground;
  }

  private void placeEveryChunk() {
    final BlockBox box = start.getBoundingBox();
    final long reference = start.getPos().toLong();
    for (int x = box.getMinX() >> 4; x <= box.getMaxX() >> 4; x++) {
      for (int z = box.getMinZ() >> 4; z <= box.getMaxZ() >> 4; z++) {
        final ChunkPos pos = new ChunkPos(x, z);
        final WorldChunk chunk = world.getChunk(x, z);
        chunk.addStructureReference(structure, reference);
        if (pos.equals(start.getPos())) {
          chunk.setStructureStart(structure, start);
        }
        chunks.add(pos);
      }
    }
    final WorldChunk home = world.getChunk(start.getPos().x, start.getPos().z);
    home.setStructureStart(structure, start);
    for (final ChunkPos pos : chunks) {
      start.place(
          world,
          world.getStructureAccessor(),
          world.getChunkManager().getChunkGenerator(),
          world.getRandom(),
          new BlockBox(
              pos.getStartX(),
              world.getBottomY(),
              pos.getStartZ(),
              pos.getStartX() + CHUNK_SIZE - 1,
              world.getTopY() - 1,
              pos.getStartZ() + CHUNK_SIZE - 1),
          pos);
    }
  }

  public VaultSite adoptAll() {
    chunks.forEach(pos -> VaultAdoption.adopt(world, pos));
    return site();
  }

  public void forgetReferenceIn(final ChunkPos pos) {
    world
        .getChunk(pos.x, pos.z)
        .getStructureReferences()
        .get(structure)
        .remove(start.getPos().toLong());
  }

  public void adoptOneChunk() {
    VaultAdoption.adopt(world, start.getPos());
  }

  public VaultSite site() {
    return VaultSites.of(world).byKey(start.getPos().toLong()).orElseThrow();
  }

  public void remove() {
    VaultSites.of(world).remove(start.getPos().toLong());
    final WorldChunk home = world.getChunk(start.getPos().x, start.getPos().z);
    home.setStructureStart(structure, StructureStart.DEFAULT);
  }
}
