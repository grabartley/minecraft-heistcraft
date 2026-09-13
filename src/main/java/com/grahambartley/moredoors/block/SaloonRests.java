package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.attachment.DoorAttachmentListener;
import com.grahambartley.moredoors.attachment.DoorAttachmentRegistry;
import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.attachment.DoorAttachmentType;
import com.mojang.serialization.Codec;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class SaloonRests {

  public static final DoorAttachmentType<Long> TYPE =
      new DoorAttachmentType<>("saloon_rest", Codec.LONG);

  public static final int CHECK_TICKS = 10;

  private static final PersistentState.Type<DoorAttachmentStore<Long>> PERSISTENT_TYPE =
      DoorAttachmentStore.persistentStateType(TYPE);

  private SaloonRests() {}

  public static void register() {
    DoorAttachmentRegistry.shared().register(TYPE, DoorAttachmentListener.discarding());
  }

  public static DoorAttachmentStore<Long> store(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(PERSISTENT_TYPE, TYPE.savedDataId());
  }

  public static void restAt(final ServerWorld world, final BlockPos pos, final long tick) {
    store(world).attach(pos, tick);
  }

  public static void settled(final ServerWorld world, final BlockPos pos) {
    store(world).detach(pos);
  }

  public static boolean isDue(final ServerWorld world, final BlockPos pos) {
    return store(world).get(pos).map(restAt -> world.getTime() >= restAt).orElse(true);
  }
}
