package com.grahambartley.heistcraft.vault.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.structure.Structure;

public final class VaultFeatureGuard {

  private static final ThreadLocal<VaultFeatureGuard> DECORATING = new ThreadLocal<>();
  private static final int NO_FEATURE = -1;

  private record Held(Predicate<BlockPos> cells, int step) {}

  private final ChunkRegion region;
  private final Long2ObjectMap<List<Held>> chunks = new Long2ObjectOpenHashMap<>();
  private final LongSet cut = new LongOpenHashSet();
  private int step = NO_FEATURE;
  private VaultColumns terrain;

  private VaultFeatureGuard(final ChunkRegion region) {
    this.region = region;
  }

  public static void decorate(final StructureWorldAccess world, final Runnable decoration) {
    if (!(world instanceof ChunkRegion region)) {
      decoration.run();
      return;
    }
    final VaultFeatureGuard outer = DECORATING.get();
    DECORATING.set(new VaultFeatureGuard(region));
    try {
      decoration.run();
    } finally {
      DECORATING.set(outer);
    }
  }

  public static boolean place(final int step, final BooleanSupplier feature) {
    final VaultFeatureGuard guard = DECORATING.get();
    if (guard == null) {
      return feature.getAsBoolean();
    }
    guard.step = step;
    guard.cut.clear();
    try {
      return feature.getAsBoolean();
    } finally {
      guard.step = NO_FEATURE;
    }
  }

  public static boolean refuses(final ChunkRegion region, final BlockPos pos) {
    final VaultFeatureGuard guard = DECORATING.get();
    if (guard == null || guard.step == NO_FEATURE || guard.region != region) {
      return false;
    }
    final long column = ColumnPos.pack(pos.getX(), pos.getZ());
    if (guard.cut.contains(column)) {
      return true;
    }
    if (guard.holds(pos)) {
      guard.cut.add(column);
      return true;
    }
    return false;
  }

  static boolean vaultKeeps(
      final int vaultStep, final int featureStep, final boolean inDecoratingChunk) {
    return !inDecoratingChunk || featureStep < vaultStep;
  }

  private boolean holds(final BlockPos pos) {
    final int chunkX = ChunkSectionPos.getSectionCoord(pos.getX());
    final int chunkZ = ChunkSectionPos.getSectionCoord(pos.getZ());
    final ChunkPos centre = region.getCenterPos();
    final boolean home = chunkX == centre.x && chunkZ == centre.z;
    for (final Held held : chunks.computeIfAbsent(ChunkPos.toLong(chunkX, chunkZ), this::heldIn)) {
      if (vaultKeeps(held.step(), step, home) && held.cells().test(pos)) {
        return true;
      }
    }
    return false;
  }

  private List<Held> heldIn(final long key) {
    final ChunkPos at = new ChunkPos(key);
    if (!region.isChunkLoaded(at.x, at.z)) {
      return List.of();
    }
    final Chunk chunk = region.getChunk(at.x, at.z);
    final List<Held> held = new ArrayList<>();
    chunk
        .getStructureReferences()
        .forEach(
            (structure, starts) -> {
              if (structure instanceof VaultStructure) {
                for (final long start : starts.toLongArray()) {
                  piecesOf(structure, start, at)
                      .forEach(
                          piece ->
                              held.add(
                                  new Held(
                                      VaultPieceCells.of(piece, templates(), terrain()),
                                      structure.getFeatureGenerationStep().ordinal())));
                }
              }
            });
    return held;
  }

  private List<StructurePiece> piecesOf(
      final Structure structure, final long startKey, final ChunkPos at) {
    final ChunkPos startChunk = new ChunkPos(startKey);
    if (!region.isChunkLoaded(startChunk.x, startChunk.z)) {
      return List.of();
    }
    final StructureStart start =
        region
            .getChunk(startChunk.x, startChunk.z, ChunkStatus.STRUCTURE_STARTS)
            .getStructureStart(structure);
    if (start == null || !start.hasChildren()) {
      return List.of();
    }
    return start.getChildren().stream()
        .filter(
            piece ->
                piece
                    .getBoundingBox()
                    .intersectsXZ(at.getStartX(), at.getStartZ(), at.getEndX(), at.getEndZ()))
        .toList();
  }

  private VaultColumns terrain() {
    if (terrain == null) {
      final ServerChunkManager manager = region.toServerWorld().getChunkManager();
      terrain = VaultColumns.of(manager.getChunkGenerator(), region, manager.getNoiseConfig());
    }
    return terrain;
  }

  private StructureTemplateManager templates() {
    return region.getServer().getStructureTemplateManager();
  }
}
