package com.grahambartley.heistcraft.vault.world;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public final class VaultSteps extends StructurePiece {

  private static final String TREADS = "treads";
  private static final String GROUNDS = "grounds";
  private static final String FACINGS = "facings";

  private final List<VaultStepPlan.Step> steps;

  public VaultSteps(final List<VaultStepPlan.Step> steps) {
    super(VaultWorldgen.stepsType(), 0, around(steps));
    this.steps = List.copyOf(steps);
  }

  public VaultSteps(final StructureContext context, final NbtCompound nbt) {
    super(VaultWorldgen.stepsType(), nbt);
    final long[] treads = nbt.getLongArray(TREADS);
    final int[] grounds = nbt.getIntArray(GROUNDS);
    final int[] facings = nbt.getIntArray(FACINGS);
    final List<VaultStepPlan.Step> read = new ArrayList<>();
    for (int i = 0; i < treads.length; i++) {
      read.add(
          new VaultStepPlan.Step(
              BlockPos.fromLong(treads[i]), Direction.byId(facings[i]), grounds[i]));
    }
    this.steps = List.copyOf(read);
  }

  public List<VaultStepPlan.Step> steps() {
    return steps;
  }

  public boolean holds(final BlockPos pos) {
    return steps.stream()
        .anyMatch(
            step ->
                step.tread().getX() == pos.getX()
                    && step.tread().getZ() == pos.getZ()
                    && pos.getY() > step.ground()
                    && pos.getY() <= step.tread().getY() + VaultStepPlan.HEADROOM);
  }

  private static BlockBox around(final List<VaultStepPlan.Step> steps) {
    return BlockBox.encompass(
            steps.stream()
                .flatMap(
                    step ->
                        Stream.of(
                            new BlockBox(step.tread()).expand(0, VaultStepPlan.HEADROOM, 0),
                            new BlockBox(step.tread().withY(step.ground()))))
                .toList())
        .orElseThrow();
  }

  @Override
  protected void writeNbt(final StructureContext context, final NbtCompound nbt) {
    nbt.putLongArray(TREADS, steps.stream().mapToLong(step -> step.tread().asLong()).toArray());
    nbt.putIntArray(GROUNDS, steps.stream().mapToInt(VaultStepPlan.Step::ground).toArray());
    nbt.putIntArray(FACINGS, steps.stream().mapToInt(step -> step.facing().getId()).toArray());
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
    for (final VaultStepPlan.Step step : steps) {
      if (!chunkBox.contains(step.tread())) {
        continue;
      }
      world.setBlockState(step.tread(), stair(step.facing()), Block.NOTIFY_LISTENERS);
      for (int up = 1; up <= VaultStepPlan.HEADROOM; up++) {
        final BlockPos space = step.tread().up(up);
        if (world.getBlockState(space).getHardness(world, space) >= 0) {
          world.setBlockState(space, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
      }
      final BlockPos.Mutable below = step.tread().mutableCopy().move(Direction.DOWN);
      while (below.getY() > step.ground()) {
        world.setBlockState(
            below, Blocks.COBBLED_DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS);
        below.move(Direction.DOWN);
      }
    }
  }

  private static BlockState stair(final Direction facing) {
    return Blocks.COBBLED_DEEPSLATE_STAIRS.getDefaultState().with(StairsBlock.FACING, facing);
  }
}
