package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.door.DoorPowerSettling;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class DoorPowerSettlingGameTest implements FabricGameTest {

  private static final String BATCH = "door-power-settling";
  private static final int SETTLE_TICKS = 10;
  private static final BlockPos SIGNAL = new BlockPos(1, 1, 2);

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aShutDoorUnderALiveSignalOpens(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    context.setBlockState(SIGNAL, Blocks.REDSTONE_BLOCK);
    shut(context);

    context.runAtTick(
        SETTLE_TICKS,
        () -> {
          DoorPowerSettling.settle(
              context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF));
          context.assertTrue(
              DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "A shut door with a signal on it should settle open");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aShutDoorWithNoSignalStaysShut(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    DoorPowerSettling.settle(
        context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF));

    context.assertTrue(
        !DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
        "Settling should never open a door nothing is powering");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void anOpenDoorWithNoSignalIsLeftOpen(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    open(context);

    DoorPowerSettling.settle(
        context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF));

    context.assertTrue(
        DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
        "Settling should never shut a door somebody opened by hand");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aWideDoorWithNoSignalIsLeftAsItStands(TestContext context) {
    final var structure = LockTestSupport.wideDoor(context);

    DoorPowerSettling.settle(context.getWorld(), structure.origin());

    context.assertTrue(
        !DoorStructureToggle.isOpen(context.getWorld(), structure),
        "Settling a wide door nothing is powering should leave it exactly as it stands");
    context.complete();
  }

  private static void open(final TestContext context) {
    setOpen(context, true);
  }

  private static void shut(final TestContext context) {
    setOpen(context, false);
  }

  private static void setOpen(final TestContext context, final boolean open) {
    for (final BlockPos pos :
        new BlockPos[] {LockTestSupport.LOWER_HALF, LockTestSupport.LOWER_HALF.up()}) {
      context.setBlockState(pos, context.getBlockState(pos).with(DoorBlock.OPEN, open));
    }
  }
}
