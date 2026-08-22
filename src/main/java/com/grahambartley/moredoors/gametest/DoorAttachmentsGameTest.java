package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.attachment.DoorAttachmentType;
import com.grahambartley.moredoors.attachment.DoorAttachments;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

/**
 * Only a running world has a real persistent state manager, so the wiring between an attachment
 * type and the world's saved data is proven here rather than against a mock.
 */
public final class DoorAttachmentsGameTest implements FabricGameTest {

  private static final String BATCH = "door-attachments";
  private static final int TICK_LIMIT = 20;
  private static final BlockPos DOOR_POS = new BlockPos(40, 70, -18);

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void repeatedLookupsShareOneStorePerWorld(TestContext context) {
    final ServerWorld world = context.getWorld();
    final DoorAttachmentType<String> type = typeNamed("shared_lookup");

    final DoorAttachmentStore<String> first = DoorAttachments.of(world, type);
    first.attach(DOOR_POS, "iron lock");
    final DoorAttachmentStore<String> second = DoorAttachments.of(world, type);

    context.assertTrue(
        first == second, "A second lookup should reuse the world's store, not build a new one");
    context.assertTrue(
        second.get(DOOR_POS).equals(Optional.of("iron lock")),
        "An attachment made through one lookup should be visible through the next");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void differentTypesDoNotSeeEachOthersAttachments(TestContext context) {
    final ServerWorld world = context.getWorld();
    final DoorAttachmentStore<String> locks =
        DoorAttachments.of(world, typeNamed("isolated_locks"));
    final DoorAttachmentStore<String> sliding =
        DoorAttachments.of(world, typeNamed("isolated_sliding"));

    locks.attach(DOOR_POS, "iron lock");

    context.assertTrue(
        !sliding.has(DOOR_POS), "A lock at a position must not surface as sliding state");
    context.assertTrue(sliding.size() == 0, "The sliding store should still be empty");
    context.complete();
  }

  private static DoorAttachmentType<String> typeNamed(final String id) {
    return new DoorAttachmentType<>(id, Codec.STRING);
  }
}
