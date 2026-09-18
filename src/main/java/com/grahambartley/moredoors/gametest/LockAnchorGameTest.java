package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.lock.LockAnchor;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class LockAnchorGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String FRAME_TEMPLATE = "more-doors:frame_pad";
  private static final String BATCH = "lock-anchor";
  private static final int TICK_LIMIT = 40;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVanillaDoorAnchorsItsLockToItsLowerHalf(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final BlockPos expected = context.getAbsolutePos(LOWER_HALF);

    context.assertTrue(
        LockAnchor.of(context.getWorld(), expected).equals(Optional.of(expected)),
        "A lower half should anchor to itself");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void clickingTheUpperHalfAnchorsToTheSameLockAsTheLower(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final BlockPos lower = context.getAbsolutePos(LOWER_HALF);

    context.assertTrue(
        LockAnchor.of(context.getWorld(), lower.up()).equals(Optional.of(lower)),
        "An upper half should anchor to the lower half, not to itself");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockThatIsNotADoorAnchorsNothing(TestContext context) {
    context.setBlockState(LOWER_HALF, Blocks.STONE);

    context.assertTrue(
        LockAnchor.of(context.getWorld(), context.getAbsolutePos(LOWER_HALF)).isEmpty(),
        "Only a door should carry a lock");
    context.complete();
  }

  @GameTest(templateName = FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyPartOfAMultiBlockDoorAnchorsToTheSameLock(TestContext context) {
    final DoorStructure structure = wideDoor(context);
    final BlockPos origin = structure.origin();

    for (final BlockPos part : structure.positions()) {
      context.assertTrue(
          LockAnchor.of(context.getWorld(), part).equals(Optional.of(origin)),
          "Part " + part + " should anchor to the structure origin " + origin);
    }
    context.complete();
  }

  private static DoorStructure wideDoor(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, Direction.NORTH, 3, 3);
    final BaseDoorBlock door = DoorTestSupport.multiBlockDoorNamed("glass_door");
    return DoorStructurePlacer.place(
            context.getWorld(),
            door,
            new Opening(context.getAbsolutePos(origin), Direction.NORTH, 3, 3),
            false)
        .orElseThrow(() -> new IllegalStateException("The wide door should have been placed"));
  }
}
