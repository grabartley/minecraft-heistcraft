package com.grahambartley.heistcraft.attachment;

import net.minecraft.server.world.ServerWorld;

public final class DoorAttachments {

  private DoorAttachments() {}

  public static <A> DoorAttachmentStore<A> of(
      final ServerWorld world, final DoorAttachmentType<A> type) {
    return world
        .getPersistentStateManager()
        .getOrCreate(DoorAttachmentStore.persistentStateType(type), type.savedDataId());
  }
}
