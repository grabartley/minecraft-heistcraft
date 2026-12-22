package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.attachment.DoorAttachmentRegistry;
import com.grahambartley.heistcraft.attachment.DoorAttachmentStore;
import com.grahambartley.heistcraft.attachment.DoorAttachmentType;
import com.grahambartley.heistcraft.attachment.DoorAttachments;
import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
import com.grahambartley.heistcraft.gametest.lock.RecordedRemovals;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class DoorAttachmentCleanupGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final String BATCH = "door-attachment-cleanup";
  private static final int TICK_LIMIT = 60;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final BlockPos UPPER_HALF = LOWER_HALF.up();

  private static final RecordedRemovals BROKEN = new RecordedRemovals();
  private static final DoorAttachmentType<String> BROKEN_LOCKS = register("cleanup_broken", BROKEN);
  private static final RecordedRemovals REPLACED = new RecordedRemovals();
  private static final RecordedRemovals OPENED = new RecordedRemovals();
  private static final RecordedRemovals UNCLAIMED = new RecordedRemovals();
  private static final RecordedRemovals UPPER = new RecordedRemovals();
  private static final DoorAttachmentType<String> UPPER_LOCKS = register("cleanup_upper", UPPER);
  private static final RecordedRemovals ISOLATED = new RecordedRemovals();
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
