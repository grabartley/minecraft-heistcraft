package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.lock.LockLeaf;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class LockLeafGameTest implements FabricGameTest {

  private static final String BATCH = "lock-leaf";
  private static final int TICK_LIMIT = 40;
  private static final String SALOON_STYLE = "saloon_door";

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlainDoorIsOneBlockOfLeaf(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    context.assertEquals(
        1,
        LockLeaf.widthAt(context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF)),
        "A vanilla door is one block of leaf");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWideLeafIsMeasuredRightAcross(TestContext context) {
    final DoorStructure door = LockTestSupport.wideDoor(context);

    context.assertEquals(
        LockTestSupport.WIDE_DOOR_SIZE,
        LockLeaf.widthAt(context.getWorld(), door.origin()),
        "A single leaf should be measured from its hinge to its opening edge");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSaloonDoorCarriesNoLeafToHangALockOn(TestContext context) {
    DoorTestSupport.placeDoor(
        context, DoorTestSupport.doorNamed(SALOON_STYLE), LockTestSupport.LOWER_HALF);

    context.assertEquals(
        0,
        LockLeaf.widthAt(context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF)),
        "A saloon door holds no lock, so it has no leaf to measure");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockThatIsNotADoorHasNoLeaf(TestContext context) {
    context.assertEquals(
        0,
        LockLeaf.widthAt(context.getWorld(), context.getAbsolutePos(new BlockPos(2, 1, 2))),
        "Empty air is not a leaf");
    context.complete();
  }
}
