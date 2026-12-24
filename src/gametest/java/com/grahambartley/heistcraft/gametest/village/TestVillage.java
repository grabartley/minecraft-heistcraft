package com.grahambartley.heistcraft.gametest.village;

import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.structure.StructurePiecesList;
import net.minecraft.structure.StructureStart;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;

final class TestVillage {

  private final ServerWorld world;
  private final BlockPos inside;
  private final BlockBox bounds;

  private TestVillage(final ServerWorld world, final BlockPos inside, final BlockBox bounds) {
    this.world = world;
    this.inside = inside;
    this.bounds = bounds;
  }

  static TestVillage around(final TestContext context) {
    final Box box = context.getTestBox();
    final TestVillage village =
        new TestVillage(
            context.getWorld(),
            BlockPos.ofFloored(box.getCenter()),
            BlockBox.create(
                BlockPos.ofFloored(box.getMinPos()), BlockPos.ofFloored(box.getMaxPos())));
    village.found();
    return village;
  }

  BlockPos inside() {
    return inside;
  }

  private void found() {
    final Structure structure =
        world
            .getRegistryManager()
            .get(RegistryKeys.STRUCTURE)
            .getOrThrow(StructureKeys.VILLAGE_PLAINS);
    final ChunkPos home = new ChunkPos(inside);
    final StructureStart start =
        new StructureStart(structure, home, 0, new StructurePiecesList(List.of(new House(bounds))));
    world.getChunk(home.x, home.z).setStructureStart(structure, start);
    chunks()
        .forEach(
            chunk ->
                world.getChunk(chunk.x, chunk.z).addStructureReference(structure, home.toLong()));
  }

  void remove() {
    chunks()
        .forEach(
            chunk -> {
              world.getChunk(chunk.x, chunk.z).setStructureStarts(Map.of());
              world.getChunk(chunk.x, chunk.z).setStructureReferences(Map.of());
            });
  }

  private List<ChunkPos> chunks() {
    return ChunkPos.stream(
            new ChunkPos(new BlockPos(bounds.getMinX(), 0, bounds.getMinZ())),
            new ChunkPos(new BlockPos(bounds.getMaxX(), 0, bounds.getMaxZ())))
        .toList();
  }

  private static final class House extends StructurePiece {

    private House(final BlockBox bounds) {
      super(StructurePieceType.JIGSAW, 0, bounds);
    }

    @Override
    protected void writeNbt(final StructureContext context, final NbtCompound nbt) {}

    @Override
    public void generate(
        final StructureWorldAccess access,
        final StructureAccessor structures,
        final ChunkGenerator generator,
        final Random random,
        final BlockBox box,
        final ChunkPos chunk,
        final BlockPos pivot) {}
  }
}
