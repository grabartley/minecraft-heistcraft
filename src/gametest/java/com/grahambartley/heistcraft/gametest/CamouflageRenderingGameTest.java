package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public final class CamouflageRenderingGameTest implements FabricGameTest {

  private static final String TEMPLATE = CamouflageTestSupport.TEMPLATE;
  private static final String BATCH = "camouflage-rendering";
  private static final int TICK_LIMIT = 40;
  private static final int SOLID_LIGHT_BLOCKED = 15;
  private static final float SOLID_SHADE = 0.2f;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aShutCellReportsItselfAsTheStoneBesideIt(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 1, 2);
    final ServerWorld world = context.getWorld();
    final BlockPos cell = door.origin();
    final BlockState state = world.getBlockState(cell);
    final BlockPos beside = cell.west();
    final BlockState stone = world.getBlockState(beside);

    context.assertTrue(state.isOpaqueFullCube(world, cell), "shut it should be an opaque cube");
    context.assertTrue(
        state.getOpacity(world, cell) == SOLID_LIGHT_BLOCKED, "shut it should stop all light");
    context.assertEquals(
        stone.getAmbientOcclusionLightLevel(world, beside),
        state.getAmbientOcclusionLightLevel(world, cell),
        "its neighbours should shade against it as they do against stone");
    context.assertTrue(
        state.getAmbientOcclusionLightLevel(world, cell) == SOLID_SHADE,
        "it should shade as a full block");
    context.assertTrue(state.shouldBlockVision(world, cell), "it should count as solid to AO");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aShutDoorCullsTheWallAndItsOwnInnerFaces(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 2, 2);
    final ServerWorld world = context.getWorld();
    final BlockPos first = door.posAt(0, 0);
    final BlockPos second = door.posAt(1, 0);
    final BlockPos jamb = first.west();

    context.assertFalse(
        Block.shouldDrawSide(world.getBlockState(jamb), world, jamb, Direction.EAST, first),
        "the wall should not draw the face it shares with the door");
    context.assertFalse(
        Block.shouldDrawSide(world.getBlockState(first), world, first, Direction.WEST, jamb),
        "the door should not draw the face it shares with the wall");
    context.assertFalse(
        Block.shouldDrawSide(world.getBlockState(first), world, first, Direction.EAST, second),
        "cells should not draw the face between them");
    context.assertTrue(
        Block.shouldDrawSide(
            world.getBlockState(first), world, first, Direction.NORTH, first.north()),
        "the face open to the air should draw");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpenLeafIsThickAndLetsLightAndTheWallThrough(final TestContext context) {
    final DoorStructure door = CamouflageTestSupport.placeIn(context, 3, 2);
    final ServerWorld world = context.getWorld();
    final BlockPos lastColumnJamb = door.posAt(2, 0).east();

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);

    context.runAtTick(
        DoorTestSupport.settledAfterLongestSwing(world.getBlockState(door.origin()).getBlock()),
        () -> {
          final BlockPos hinge = door.openPosAt(0, 0);
          final BlockState state = world.getBlockState(hinge);
          final Box leaf = state.getOutlineShape(world, hinge).getBoundingBox();
          context.assertTrue(
              Math.abs(leaf.getLengthX() - CamouflageDoorBlock.LEAF_THICKNESS) < 1.0e-6
                  && leaf.getLengthZ() == 1.0,
              "open, the leaf should be thick against its hinge side, not " + leaf);
          context.assertTrue(leaf.minX == 0.0, "the leaf should sit on the hinge side");
          context.assertTrue(state.getOpacity(world, hinge) == 0, "open it should pass light");
          final BlockPos jamb = hinge.west();
          context.assertFalse(
              Block.shouldDrawSide(world.getBlockState(hinge), world, hinge, Direction.WEST, jamb),
              "the hinge face of the leaf should cull against the jamb");
          context.assertTrue(
              Block.shouldDrawSide(
                  world.getBlockState(lastColumnJamb),
                  world,
                  lastColumnJamb,
                  Direction.WEST,
                  door.posAt(2, 0)),
              "the wall beside the empty doorway should draw again");
          final BlockPos nextCell = door.openPosAt(1, 0);
          context.assertFalse(
              Block.shouldDrawSide(
                  world.getBlockState(hinge), world, hinge, Direction.NORTH, nextCell),
              "cells of a wide leaf should meet with no inner face");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoubleDoorAndAFiveByFiveCopyEveryCell(final TestContext context) {
    final DoorStructure pair = CamouflageTestSupport.placeIn(context, 4, 3);
    context.assertTrue(pair.isDouble(), "an even width should split");
    for (final BlockPos pos : pair.positions()) {
      context.assertTrue(
          CamouflageTestSupport.lookAt(context, pos).isOf(Blocks.STONE),
          "every cell of the double door should have a look");
    }
    DoorStructureToggle.setOpen(context.getWorld(), pair, true, null);
    for (final BlockPos pos : pair.openPositions()) {
      context.assertTrue(
          CamouflageTestSupport.lookAt(context, pos).isOf(Blocks.STONE),
          "every open cell should have a look");
    }
    context.complete();
  }
}
