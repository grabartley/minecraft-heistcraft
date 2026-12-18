package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultStepPlan;
import com.grahambartley.heistcraft.vault.world.VaultSteps;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureContext;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

public final class VaultStepsGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;

  private static List<VaultStepPlan.Step> across(final BlockPos start) {
    return List.of(
        new VaultStepPlan.Step(start, Direction.WEST, start.getY() - 3),
        new VaultStepPlan.Step(start.east().down(), Direction.WEST, start.getY() - 3));
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void stepsSurviveASaveAndLoad(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSteps steps = new VaultSteps(across(new BlockPos(15, 70, 3)));
    final VaultSteps read =
        new VaultSteps(StructureContext.from(world), steps.toNbt(StructureContext.from(world)));
    context.assertTrue(read.steps().equals(steps.steps()), "The steps should read back the same");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void stepsSplitAcrossTwoChunksAreLaidInEach(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final BlockPos edge = context.getAbsolutePos(new BlockPos(4, 4, 4));
    final VaultSteps steps = new VaultSteps(across(edge));
    final ChunkPos each = new ChunkPos(edge);
    for (final BlockBox box :
        List.of(
            new BlockBox(
                edge.getX() - 8,
                world.getBottomY(),
                edge.getZ() - 8,
                edge.getX(),
                world.getTopY(),
                edge.getZ() + 8),
            new BlockBox(
                edge.getX() + 1,
                world.getBottomY(),
                edge.getZ() - 8,
                edge.getX() + 8,
                world.getTopY(),
                edge.getZ() + 8))) {
      steps.generate(
          world,
          world.getStructureAccessor(),
          world.getChunkManager().getChunkGenerator(),
          Random.create(0L),
          box,
          each,
          edge);
    }
    context.assertTrue(
        world.getBlockState(edge).isOf(Blocks.COBBLED_DEEPSLATE_STAIRS)
            && world.getBlockState(edge).get(StairsBlock.FACING) == Direction.WEST,
        "The first tread faces back to the door");
    context.assertTrue(
        world.getBlockState(edge.east().down()).isOf(Blocks.COBBLED_DEEPSLATE_STAIRS),
        "The tread in the other chunk is laid");
    context.assertTrue(
        world.getBlockState(edge.down()).isOf(Blocks.COBBLED_DEEPSLATE)
            && world.getBlockState(edge.down(2)).isOf(Blocks.COBBLED_DEEPSLATE),
        "The tread is filled down to its ground");
    context.assertTrue(
        world.getBlockState(edge.up()).isAir() && world.getBlockState(edge.up(3)).isAir(),
        "Headroom is cleared over the tread");
    context.complete();
  }
}
