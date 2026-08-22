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
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Cleanup only exists because the world changes underneath a position-keyed store, so every case
 * has to be driven through a real door standing in a real world rather than through the store.
 */
public final class DoorAttachmentCleanupGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String BATCH = "door-attachment-cleanup";
  private static final int TICK_LIMIT = 60;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final BlockPos UPPER_HALF = LOWER_HALF.up();

  private static final RecordedRemovals BROKEN = new RecordedRemovals();
  private static final DoorAttachmentType<String> BROKEN_LOCKS = register("cleanup_broken", BROKEN);
  private static final RecordedRemovals REPLACED = new RecordedRemovals();
  private static final DoorAttachmentType<String> REPLACED_LOCKS =
      register("cleanup_replaced", REPLACED);
  private static final RecordedRemovals OPENED = new RecordedRemovals();
  private static final DoorAttachmentType<String> OPENED_LOCKS = register("cleanup_opened", OPENED);
  private static final RecordedRemovals UNCLAIMED = new RecordedRemovals();
  private static final DoorAttachmentType<String> UNCLAIMED_LOCKS =
      register("cleanup_unclaimed", UNCLAIMED);
  private static final RecordedRemovals UPPER = new RecordedRemovals();
  private static final DoorAttachmentType<String> UPPER_LOCKS = register("cleanup_upper", UPPER);
  private static final RecordedRemovals ISOLATED = new RecordedRemovals();
  private static final DoorAttachmentType<String> ISOLATED_LOCKS =
      register("cleanup_isolated", ISOLATED);
  private static final RecordedRemovals SAVED = new RecordedRemovals();
  private static final DoorAttachmentType<String> SAVED_LOCKS = register("cleanup_saved", SAVED);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorBrokenByAPlayerLosesItsAttachment(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, BROKEN_LOCKS);

    context.getWorld().breakBlock(doorPos, true, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        !storeFor(context, BROKEN_LOCKS).has(doorPos),
        "Breaking a door should leave no attachment behind at " + doorPos);
    context.assertTrue(
        BROKEN.causeAt(doorPos).equals(Optional.of(DoorRemovalCause.BROKEN)),
        "A broken door should report BROKEN, got " + BROKEN.causeAt(doorPos));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorReplacedByAnotherBlockLosesItsAttachment(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, REPLACED_LOCKS);

    context.setBlockState(LOWER_HALF, Blocks.STONE);

    context.assertTrue(
        !storeFor(context, REPLACED_LOCKS).has(doorPos),
        "A replaced door must not hand its attachment to the block that took its place");
    context.assertTrue(
        REPLACED.causeAt(doorPos).equals(Optional.of(DoorRemovalCause.REPLACED)),
        "A replaced door should report REPLACED, got " + REPLACED.causeAt(doorPos));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void openingADoorKeepsItsAttachment(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, OPENED_LOCKS);

    context.useBlock(LOWER_HALF, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(DoorTestSupport.isOpen(context, LOWER_HALF), "The door should have opened");
    context.assertTrue(
        storeFor(context, OPENED_LOCKS).get(doorPos).equals(Optional.of("iron lock")),
        "Swinging a door open is not the door leaving, so its attachment must survive");
    context.assertTrue(OPENED.isEmpty(), "Opening a door should not report a removal");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorMovedAwayWithoutClaimingItsAttachmentDropsIt(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, UNCLAIMED_LOCKS);

    context
        .getWorld()
        .setBlockState(doorPos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.MOVED);

    context.assertTrue(
        !storeFor(context, UNCLAIMED_LOCKS).has(doorPos),
        "A mover that does not relocate an attachment must not leave it pointing at empty air");
    context.assertTrue(
        UNCLAIMED.causeAt(doorPos).equals(Optional.of(DoorRemovalCause.MOVED)),
        "A door moved away should report MOVED, got " + UNCLAIMED.causeAt(doorPos));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingTheUpperHalfClearsTheLowerHalfAttachment(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, UPPER_LOCKS);

    context
        .getWorld()
        .breakBlock(
            context.getAbsolutePos(UPPER_HALF), true, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        !(context.getBlockState(LOWER_HALF).getBlock() instanceof DoorBlock),
        "Breaking the upper half should take the lower half with it");
    context.assertTrue(
        !storeFor(context, UPPER_LOCKS).has(doorPos),
        "The attachment on the lower half must go when the lower half does");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void cleanupInOneWorldLeavesAnotherWorldAlone(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, ISOLATED_LOCKS);
    final ServerWorld nether = context.getWorld().getServer().getWorld(World.NETHER);
    context.assertTrue(nether != null, "The test server should have a nether to isolate against");
    DoorAttachments.of(nether, ISOLATED_LOCKS).attach(doorPos, "nether lock");

    context.getWorld().breakBlock(doorPos, true, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        !storeFor(context, ISOLATED_LOCKS).has(doorPos),
        "The overworld attachment should have gone with its door");
    context.assertTrue(
        DoorAttachments.of(nether, ISOLATED_LOCKS).get(doorPos).equals(Optional.of("nether lock")),
        "Breaking a door in one world must not reach into another world's store");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAttachmentSurvivesTheWorldBeingSavedAndTicked(TestContext context) {
    final BlockPos doorPos = lockedDoorAt(context, SAVED_LOCKS);

    context.getWorld().getPersistentStateManager().save();

    context.runAtTick(
        40,
        () -> {
          context.assertTrue(
              storeFor(context, SAVED_LOCKS).get(doorPos).equals(Optional.of("iron lock")),
              "Persisting and ticking a world must not disturb a standing door's attachment");
          context.assertTrue(SAVED.isEmpty(), "Nothing should have reported a removal");
          context.complete();
        });
  }

  private static BlockPos lockedDoorAt(
      final TestContext context, final DoorAttachmentType<String> type) {
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, LOWER_HALF);
    final BlockPos doorPos = context.getAbsolutePos(LOWER_HALF);
    storeFor(context, type).attach(doorPos, "iron lock");
    return doorPos;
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
