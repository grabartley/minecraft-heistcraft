package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.attachment.DoorAttachmentListener;
import com.grahambartley.moredoors.attachment.DoorAttachmentRegistry;
import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.attachment.DoorAttachmentType;
import com.grahambartley.moredoors.attachment.DoorAttachments;
import com.mojang.serialization.Codec;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class SaloonRests {

  public static final DoorAttachmentType<Long> TYPE =
      new DoorAttachmentType<>("saloon_rest", Codec.LONG);

  public static final int CHECK_TICKS = 10;

  private SaloonRests() {}

  public static void register() {
    DoorAttachmentRegistry.shared().register(TYPE, DoorAttachmentListener.discarding());
  }

  public static DoorAttachmentStore<Long> store(final ServerWorld world) {
    return DoorAttachments.of(world, TYPE);
  }

  public static void restAt(final ServerWorld world, final BlockPos pos, final long tick) {
    restAt(store(world), pos, tick);
  }

  public static void restAt(
      final DoorAttachmentStore<Long> store, final BlockPos pos, final long tick) {
    store.attach(pos, tick);
  }

  public static void settled(final ServerWorld world, final BlockPos pos) {
    settled(store(world), pos);
  }

  public static void settled(final DoorAttachmentStore<Long> store, final BlockPos pos) {
    store.detach(pos);
  }

  public static boolean isDue(final ServerWorld world, final BlockPos pos) {
    return isDue(store(world), pos, world.getTime());
  }

  public static boolean isDue(
      final DoorAttachmentStore<Long> store, final BlockPos pos, final long now) {
    return store.get(pos).map(restAt -> now >= restAt).orElse(true);
  }
}
