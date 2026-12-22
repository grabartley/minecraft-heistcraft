package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.structure.DoorLeafSplit;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class MultiBlockDoorSwingGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:frame_pad";
  private static final String BATCH = "multi-block-door-swings";
  private static final int TICK_LIMIT = 40;
  private static final Direction FACING = MultiBlockTestSupport.FACING;
  private static final String STYLE = MultiBlockTestSupport.STYLE;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorWithNoRoomToSwingRefusesToOpen(TestContext context) {
    final DoorStructure door = MultiBlockTestSupport.place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    final BlockPos blocked = door.swingOnlyPositions().get(0);

    world.setBlockState(blocked, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);
    final boolean swung = DoorStructureToggle.setOpen(world, door, true, null);

    context.assertTrue(!swung, "A leaf with nowhere to go should refuse to swing");
    context.assertTrue(
        world.getBlockState(blocked).isOf(Blocks.OBSIDIAN),
        "Refusing to swing should leave what is in the way alone");
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock
              && !world.getBlockState(pos).get(DoorBlock.OPEN),
          "A refused swing should leave the door shut and whole at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpeningWithNoRoomToSwingRefusesToPlace(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 3, 2);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 3, 2);
    final DoorStructure would =
        new DoorStructure(opening.origin(), FACING, 3, 2, DoorLeafSplit.leftLeafWidth(3, true));
    context
        .getWorld()
        .setBlockState(
            would.swingOnlyPositions().get(0), Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);

    final Optional<DoorStructure> placed =
        DoorStructurePlacer.place(
            context.getWorld(), DoorTestSupport.multiBlockDoorNamed(STYLE), opening, true);

    context.assertTrue(placed.isEmpty(), "A door with nowhere to swing should refuse to place");
    context.assertTrue(
        DoorStructurePlacer.refusalFor(context.getWorld(), opening, true).orElseThrow()
            == RefusalReason.NO_ROOM_TO_SWING,
        "A blocked arc should name itself rather than any other refusal");
    for (final BlockPos pos : opening.positions()) {
      context.assertTrue(
          !(context.getWorld().getBlockState(pos).getBlock() instanceof DoorBlock),
          "A refused placement should leave no door block at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void closingReclaimsADoorwayThatWasBuiltIntoWhileOpen(TestContext context) {
    final DoorStructure door = MultiBlockTestSupport.place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    DoorStructureToggle.setOpen(world, door, true, null);
    final BlockPos intruder = door.posAt(2, 0);
    world.setBlockState(intruder, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);

    final boolean closed = DoorStructureToggle.setOpen(world, door, false, null);

    context.assertTrue(closed, "A door must always be able to come back to its own doorway");
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock,
          "Closing should reclaim the whole doorway, missing at " + pos);
    }
    context.runAtTick(
        context.getTick() + 5,
        () -> {
          context.assertTrue(
              MultiBlockTestSupport.countDropped(context, door, Blocks.OBSIDIAN.asItem()) == 1,
              "What was in the doorway should be returned rather than deleted");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockedArcRefusesThePowerWithoutRecordingIt(TestContext context) {
    final DoorStructure door = MultiBlockTestSupport.place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    final BlockPos blocked = door.swingOnlyPositions().get(0);
    final BlockPos lever = door.posAt(2, 0).offset(FACING.getOpposite());
    world.setBlockState(blocked, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);
    world.setBlockState(lever, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

    context.runAtTick(
        context.getTick() + 6,
        () -> {
          context.assertTrue(
              !DoorStructureToggle.isOpen(world, door), "A blocked arc should refuse the power");
          context.assertTrue(
              world.getBlockState(door.origin()).getBlock() instanceof DoorBlock
                  && !world.getBlockState(door.origin()).get(DoorBlock.POWERED),
              "A refused swing must not record itself as powered, or the door is stranded shut");
          context.assertTrue(
              world.getBlockState(blocked).isOf(Blocks.OBSIDIAN),
              "Refusing should leave what is in the arc alone");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void closingOverALiveSignalLeavesTheDoorTellingTheTruth(TestContext context) {
    final DoorStructure door = MultiBlockTestSupport.place(context, 3, 3, true);
    final ServerWorld world = context.getWorld();
    final BlockPos lever = door.posAt(2, 0).offset(FACING.getOpposite());
    world.setBlockState(lever, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

    context.runAtTick(
        context.getTick() + 6,
        () -> {
          context.assertTrue(
              DoorStructureToggle.isOpen(world, door),
              "Power should open it first: origin="
                  + world.getBlockState(door.origin())
                  + " lever="
                  + world.getBlockState(lever)
                  + " arc="
                  + door.swingOnlyPositions().stream()
                      .map(at -> world.getBlockState(at).getBlock().toString())
                      .toList());
          world.setBlockState(
              door.posAt(1, 0), Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
          world.setBlockState(lever, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
          DoorStructureToggle.setOpen(world, door, false, null);
        });
    context.runAtTick(
        context.getTick() + 16,
        () -> {
          for (final BlockPos pos : door.positions()) {
            context.assertTrue(
                world.getBlockState(pos).getBlock() instanceof DoorBlock,
                "The door should have reclaimed its whole doorway, missing at " + pos);
          }
          context.assertTrue(
              !world.getBlockState(door.origin()).get(DoorBlock.POWERED),
              "A door that closed over a broken signal must not record itself as still powered");
          context.complete();
        });
  }
}
