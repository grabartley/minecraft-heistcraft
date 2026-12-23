package com.grahambartley.heistcraft.stun;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

final class EntityClock {

  private final AttachmentType<Long> until;

  private EntityClock(final AttachmentType<Long> until) {
    this.until = until;
  }

  static EntityClock register(final String name) {
    return new EntityClock(
        AttachmentRegistry.create(
            Identifier.of(HeistCraft.MOD_ID, name), builder -> builder.persistent(Codec.LONG)));
  }

  void run(final Entity entity, final int ticks) {
    final long now = entity.getWorld().getTime();
    entity.setAttached(until, StunClock.until(now, ticks, entity.getAttachedOrElse(until, now)));
  }

  boolean running(final Entity entity) {
    return left(entity) > 0L;
  }

  long left(final Entity entity) {
    if (!entity.hasAttached(until)) {
      return 0L;
    }
    final long now = entity.getWorld().getTime();
    final long end = entity.getAttachedOrElse(until, now);
    if (StunClock.active(now, end)) {
      return end - now;
    }
    entity.removeAttached(until);
    return 0L;
  }
}
