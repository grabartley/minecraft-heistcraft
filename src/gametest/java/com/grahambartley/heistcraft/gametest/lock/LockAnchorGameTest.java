package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.lock.LockAnchor;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class LockAnchorGameTest implements FabricGameTest {

  private static final String BATCH = "lock-anchor";

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aVanillaDoorAnchorsItsLockToItsLowerHalf(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final BlockPos expected = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context.assertTrue(
        LockAnchor.of(context.getWorld(), expected).equals(Optional.of(expected)),
        "A lower half should anchor to itself");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void clickingTheUpperHalfAnchorsToTheSameLockAsTheLower(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final BlockPos lower = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context.assertTrue(
        LockAnchor.of(context.getWorld(), lower.up()).equals(Optional.of(lower)),
        "An upper half should anchor to the lower half, not to itself");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aBlockThatIsNotADoorAnchorsNothing(TestContext context) {
    context.setBlockState(LockTestSupport.LOWER_HALF, Blocks.STONE);

    context.assertTrue(
        LockAnchor.of(context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF))
            .isEmpty(),
        "Only a door should carry a lock");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void everyPartOfAMultiBlockDoorAnchorsToTheSameLock(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    final BlockPos origin = structure.origin();

    for (final BlockPos part : structure.positions()) {
      context.assertTrue(
          LockAnchor.of(context.getWorld(), part).equals(Optional.of(origin)),
          "Part " + part + " should anchor to the structure origin " + origin);
    }
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aVanillaDoorsLockGuardsBothHalves(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final BlockPos lower = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context.assertTrue(
        LockAnchor.cellsOf(context.getWorld(), lower).equals(List.of(lower, lower.up())),
        "A vanilla door's lock should guard its lower and upper half");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aLockLandingOffAPistonGuardsOnlyItsOwnCell(TestContext context) {
    final BlockPos landing = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context.assertTrue(
        LockAnchor.cellsOf(context.getWorld(), landing).equals(List.of(landing)),
        "The piston has not placed the trapdoor yet, so the cell above is not guarded");

    context.setBlockState(LockTestSupport.LOWER_HALF, Blocks.MOVING_PISTON);
    context.assertTrue(
        LockAnchor.cellsOf(context.getWorld(), landing).equals(List.of(landing)),
        "A trapdoor still in flight guards one cell too");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aMultiBlockDoorsLockGuardsEveryCellItOpensOrClosesInto(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    final Set<BlockPos> occupied = new HashSet<>(doorCellsIn(context));
    context.assertTrue(
        DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "The wide door should swing open to show the cells it opens into");
    occupied.addAll(doorCellsIn(context));

    context.assertTrue(
        Set.copyOf(LockAnchor.cellsOf(context.getWorld(), structure.origin())).equals(occupied),
        "A wide door's lock should guard exactly the cells the door fills, shut or swung open");
    context.complete();
  }

  private static Set<BlockPos> doorCellsIn(final TestContext context) {
    final Set<BlockPos> cells = new HashSet<>();
    context.forEachRelativePos(
        relative -> {
          if (context.getBlockState(relative).getBlock() instanceof DoorBlock) {
            cells.add(context.getAbsolutePos(relative).toImmutable());
          }
        });
    return cells;
  }
}
