package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.attachment.DoorAttachmentType;
import com.grahambartley.moredoors.attachment.DoorAttachments;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;

/**
 * Attachments outlive the session that made them, and nothing short of a real world save proves it:
 * the file has to land in the world directory and decode back through the world's own registries.
 */
public final class DoorAttachmentStoreGameTest implements FabricGameTest {

  private static final String BATCH = "door-attachment-persistence";
  private static final int TICK_LIMIT = 20;
  private static final String SAVED_STATE_KEY = "data";
  private static final BlockPos DOOR_POS = new BlockPos(-64, 63, 128);

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAttachmentIsWrittenIntoTheWorldSave(TestContext context) {
    final ServerWorld world = context.getWorld();
    final DoorAttachmentType<String> type = typeNamed("persisted_lock");

    DoorAttachments.of(world, type).attach(DOOR_POS, "iron lock");
    world.getPersistentStateManager().save();

    final Path savedFile = savedFileFor(context, type);
    context.assertTrue(
        Files.exists(savedFile), "Saving the world should leave attachments at " + savedFile);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSavedAttachmentDecodesBackFromDisk(TestContext context) {
    final ServerWorld world = context.getWorld();
    final DoorAttachmentType<String> type = typeNamed("reloaded_lock");

    DoorAttachments.of(world, type).attach(DOOR_POS, "gold lock");
    world.getPersistentStateManager().save();

    final DoorAttachmentStore<String> reloaded = readFromDisk(context, type);
    context.assertTrue(
        reloaded.get(DOOR_POS).equals(Optional.of("gold lock")),
        "A reloaded store should hold the attachment, got " + reloaded.get(DOOR_POS));
    context.assertTrue(reloaded.size() == 1, "Exactly one attachment should have survived");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDetachedAttachmentDoesNotComeBack(TestContext context) {
    final ServerWorld world = context.getWorld();
    final DoorAttachmentType<String> type = typeNamed("detached_lock");
    final DoorAttachmentStore<String> store = DoorAttachments.of(world, type);

    store.attach(DOOR_POS, "iron lock");
    world.getPersistentStateManager().save();
    store.detach(DOOR_POS);
    world.getPersistentStateManager().save();

    final DoorAttachmentStore<String> reloaded = readFromDisk(context, type);
    context.assertTrue(
        !reloaded.has(DOOR_POS), "A detached attachment must not survive the next save");
    context.complete();
  }

  private static DoorAttachmentStore<String> readFromDisk(
      final TestContext context, final DoorAttachmentType<String> type) {
    final Path savedFile = savedFileFor(context, type);
    try {
      final NbtCompound saved =
          NbtIo.readCompressed(savedFile, NbtSizeTracker.ofUnlimitedBytes())
              .getCompound(SAVED_STATE_KEY);
      return DoorAttachmentStore.fromNbt(type, saved, context.getWorld().getRegistryManager());
    } catch (final IOException failure) {
      throw new AssertionError("Could not read saved attachments at " + savedFile, failure);
    }
  }

  private static Path savedFileFor(
      final TestContext context, final DoorAttachmentType<String> type) {
    return context
        .getWorld()
        .getServer()
        .getSavePath(WorldSavePath.ROOT)
        .normalize()
        .resolve("data")
        .resolve(type.savedDataId() + ".dat");
  }

  private static DoorAttachmentType<String> typeNamed(final String id) {
    return new DoorAttachmentType<>(id, Codec.STRING);
  }
}
