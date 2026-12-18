package com.grahambartley.heistcraft.vault.world;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public final class VaultBasin extends StructurePiece {

  private static final String PLAN = "plan";

  private final VaultBasinPlan plan;

  public VaultBasin(final VaultBasinPlan plan) {
    super(VaultWorldgen.basinType(), 0, plan.box());
    this.plan = plan;
  }

  public VaultBasin(final StructureContext context, final NbtCompound nbt) {
    this(VaultBasinPlan.CODEC.parse(NbtOps.INSTANCE, nbt.get(PLAN)).getOrThrow());
  }

  public static Optional<BlockBox> builtBounds(final List<StructurePiece> pieces) {
    return BlockBox.encompass(
        pieces.stream()
            .filter(piece -> !(piece instanceof VaultBasin))
            .map(StructurePiece::getBoundingBox)
            .toList());
  }

  @Override
  protected void writeNbt(final StructureContext context, final NbtCompound nbt) {
    nbt.put(PLAN, VaultBasinPlan.CODEC.encodeStart(NbtOps.INSTANCE, plan).getOrThrow());
  }

  public Predicate<BlockPos> cells(final VaultColumns terrain) {
    return plan.cells(terrain);
  }

  @Override
  public void generate(
      final StructureWorldAccess world,
      final StructureAccessor structures,
      final ChunkGenerator generator,
      final Random random,
      final BlockBox chunkBox,
      final ChunkPos chunk,
      final BlockPos pivot) {
    final BlockPos.Mutable reading = new BlockPos.Mutable();
    plan.place(
        chunkBox,
        VaultColumns.of(generator, world, world.toServerWorld().getChunkManager().getNoiseConfig()),
        (x, y, z) -> world.getBlockState(reading.set(x, y, z)),
        (pos, state) -> world.setBlockState(pos, state, Block.NOTIFY_LISTENERS));
  }
}
