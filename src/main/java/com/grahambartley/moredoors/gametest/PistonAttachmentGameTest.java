package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.attachment.DoorAttachmentRegistry;
import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.attachment.DoorAttachmentType;
import com.grahambartley.moredoors.attachment.DoorAttachments;
import com.grahambartley.moredoors.attachment.DoorRemovalCause;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * A piston is the one mover in vanilla that takes a block somewhere else, and whether an attachment
 * follows it, or is dropped, can only be settled by an actual piston firing in an actual world.
 */
public final class PistonAttachmentGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String BATCH = "door-attachment-piston";
  private static final int TICK_LIMIT = 80;
  private static final int SETTLE_TICK = 30;
  private static final int RETRACT_SETTLE_TICK = 60;
  private static final long POWERED_TICKS = 10L;

  private static final BlockPos POWER = new BlockPos(0, 1, 2);
  private static final BlockPos PISTON = new BlockPos(1, 1, 2);
  private static final BlockPos PUSHED = new BlockPos(2, 1, 2);
  private static final BlockPos DESTINATION = new BlockPos(3, 1, 2);
  private static final BlockPos FAR_DESTINATION = new BlockPos(4, 1, 2);

  private static final RecordedRemovals DESTROYED = new RecordedRemovals();
  private static final DoorAttachmentType<String> DESTROYED_LOCKS =
      register("piston_destroyed", DESTROYED);
  private static final RecordedRemovals CARRIED = new RecordedRemovals();
  private static final DoorAttachmentType<String> CARRIED_LOCKS =
      register("piston_carried", CARRIED);
  private static final RecordedRemovals COLUMN = new RecordedRemovals();
  private static final DoorAttachmentType<String> COLUMN_LOCKS = register("piston_column", COLUMN);
  private static final RecordedRemovals PULLED = new RecordedRemovals();
  private static final DoorAttachmentType<String> PULLED_LOCKS = register("piston_pulled", PULLED);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPistonDestroyingADoorRemovesItsAttachment(TestContext context) {
    placePiston(context, Blocks.PISTON);
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, PUSHED);
    final BlockPos doorPos = context.getAbsolutePos(PUSHED);
    storeFor(context, DESTROYED_LOCKS).attach(doorPos, "iron lock");

    context.putAndRemoveRedstoneBlock(POWER, POWERED_TICKS);

    context.runAtTick(
        SETTLE_TICK,
        () -> {
          context.assertTrue(
              !(context.getBlockState(PUSHED).getBlock() instanceof DoorBlock),
              "A piston should have destroyed the door it pushed into");
          context.assertTrue(
              !storeFor(context, DESTROYED_LOCKS).has(doorPos),
              "A door destroyed by a piston must not leave its attachment on empty air");
          context.assertTrue(
              DESTROYED.causeAt(doorPos).equals(Optional.of(DoorRemovalCause.BROKEN)),
              "A door broken by a piston should report BROKEN, got " + DESTROYED.causeAt(doorPos));
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPistonMovingABlockCarriesItsAttachmentAlong(TestContext context) {
    placePiston(context, Blocks.PISTON);
    context.setBlockState(PUSHED, Blocks.STONE);
    final BlockPos from = context.getAbsolutePos(PUSHED);
    final BlockPos to = context.getAbsolutePos(DESTINATION);
    storeFor(context, CARRIED_LOCKS).attach(from, "iron lock");

    context.putAndRemoveRedstoneBlock(POWER, POWERED_TICKS);

    context.runAtTick(
        SETTLE_TICK,
        () -> {
          context.assertTrue(
              context.getBlockState(DESTINATION).isOf(Blocks.STONE),
              "The piston should have pushed the block one along");
          context.assertTrue(
              storeFor(context, CARRIED_LOCKS).get(to).equals(Optional.of("iron lock")),
              "The attachment should have followed the block to " + to);
          context.assertTrue(
              !storeFor(context, CARRIED_LOCKS).has(from),
              "The attachment must not also be left at the position the block came from");
          context.assertTrue(
              CARRIED.isEmpty(), "A carried attachment should not be reported as removed");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPistonPushingAColumnShiftsEveryAttachment(TestContext context) {
    placePiston(context, Blocks.PISTON);
    context.setBlockState(PUSHED, Blocks.STONE);
    context.setBlockState(DESTINATION, Blocks.STONE);
    final BlockPos nearest = context.getAbsolutePos(PUSHED);
    final BlockPos middle = context.getAbsolutePos(DESTINATION);
    final BlockPos furthest = context.getAbsolutePos(FAR_DESTINATION);
    storeFor(context, COLUMN_LOCKS).attach(nearest, "first lock");
    storeFor(context, COLUMN_LOCKS).attach(middle, "second lock");

    context.putAndRemoveRedstoneBlock(POWER, POWERED_TICKS);

    context.runAtTick(
        SETTLE_TICK,
        () -> {
          final DoorAttachmentStore<String> store = storeFor(context, COLUMN_LOCKS);
          context.assertTrue(
              store.get(middle).equals(Optional.of("first lock")),
              "The nearest attachment should have shifted one along, got " + store.get(middle));
          context.assertTrue(
              store.get(furthest).equals(Optional.of("second lock")),
              "The furthest attachment should have shifted one along, got " + store.get(furthest));
          context.assertTrue(
              !store.has(nearest), "Nothing should be left where the column started");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStickyPistonPullingABlockBackCarriesItsAttachmentBack(TestContext context) {
    placePiston(context, Blocks.STICKY_PISTON);
    context.setBlockState(PUSHED, Blocks.STONE);
    final BlockPos start = context.getAbsolutePos(PUSHED);
    storeFor(context, PULLED_LOCKS).attach(start, "iron lock");

    context.putAndRemoveRedstoneBlock(POWER, POWERED_TICKS);

    context.runAtTick(
        RETRACT_SETTLE_TICK,
        () -> {
          context.assertTrue(
              context.getBlockState(PUSHED).isOf(Blocks.STONE),
              "The sticky piston should have pulled the block back where it started");
          context.assertTrue(
              storeFor(context, PULLED_LOCKS).get(start).equals(Optional.of("iron lock")),
              "The attachment should have come back with the block it belongs to");
          context.assertTrue(
              !storeFor(context, PULLED_LOCKS).has(context.getAbsolutePos(DESTINATION)),
              "Nothing should be left at the position the block was pushed to");
          context.complete();
        });
  }

  private static void placePiston(final TestContext context, final Block block) {
    final BlockState piston = block.getDefaultState().with(FacingBlock.FACING, Direction.EAST);
    context.setBlockState(PISTON, piston);
  }

  private static DoorAttachmentStore<String> storeFor(
      final TestContext context, final DoorAttachmentType<String> type) {
    return DoorAttachments.of(context.getWorld(), type);
  }

  private static DoorAttachmentType<String> register(
      final String id, final RecordedRemovals removals) {
    return DoorAttachmentRegistry.shared()
        .register(new DoorAttachmentType<>(id, Codec.STRING), removals);
  }
}
