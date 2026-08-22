package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.door.OpenDoorHandler;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

/**
 * Opening is the one handler that mutates real block state, so it can only be proven against a door
 * standing in a loaded world. Unit tests cover the routing decision, not the swing.
 */
public final class OpenDoorHandlerGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String BATCH = "door-interaction";
  private static final int TICK_LIMIT = 20;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final BlockPos UPPER_HALF = LOWER_HALF.up();

  private final OpenDoorHandler handler = new OpenDoorHandler();

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aClosedWoodenDoorSwingsOpen(TestContext context) {
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, LOWER_HALF);

    final ActionResult result = interactWithLowerHalf(context);

    context.assertTrue(
        result == ActionResult.SUCCESS, "Opening a wooden door should claim the interaction");
    context.assertTrue(
        DoorTestSupport.isOpen(context, LOWER_HALF), "The clicked half should now be open");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void openingTheLowerHalfCarriesTheUpperHalfWithIt(TestContext context) {
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, LOWER_HALF);

    interactWithLowerHalf(context);

    context.assertTrue(
        DoorTestSupport.isOpen(context, UPPER_HALF),
        "The upper half should follow the lower half rather than staying shut");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpenWoodenDoorSwingsClosedAgain(TestContext context) {
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, LOWER_HALF);

    interactWithLowerHalf(context);
    final ActionResult result = interactWithLowerHalf(context);

    context.assertTrue(
        result == ActionResult.SUCCESS, "Closing a wooden door should claim the interaction");
    context.assertTrue(
        !DoorTestSupport.isOpen(context, LOWER_HALF), "A second interaction should close the door");
    context.assertTrue(
        !DoorTestSupport.isOpen(context, UPPER_HALF), "Both halves should close together");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anIronDoorIsLeftToItsRedstone(TestContext context) {
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.IRON_DOOR, LOWER_HALF);

    final ActionResult result = interactWithLowerHalf(context);

    context.assertTrue(
        result == ActionResult.PASS, "A hand-proof door should pass the interaction on");
    context.assertTrue(
        !DoorTestSupport.isOpen(context, LOWER_HALF), "An iron door should not open by hand");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockThatIsNotADoorIsPassedOver(TestContext context) {
    context.setBlockState(LOWER_HALF, Blocks.STONE);

    final ActionResult result = interactWithLowerHalf(context);

    context.assertTrue(
        result == ActionResult.PASS, "A non-door block should pass straight through");
    context.complete();
  }

  private ActionResult interactWithLowerHalf(final TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final BlockPos absolutePos = context.getAbsolutePos(LOWER_HALF);

    return handler.handle(
        new DoorInteractionContext(
            context.getWorld(),
            absolutePos,
            context.getBlockState(LOWER_HALF),
            player,
            DoorTestSupport.hitOn(context, LOWER_HALF)));
  }
}
