package com.grahambartley.heistcraft.lock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;

public record DoorLock(UUID id, LockMetal metal, boolean locked, boolean alarmed) {

  public static final Codec<DoorLock> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("id").forGetter(DoorLock::id),
                      LockMetal.CODEC.fieldOf("metal").forGetter(DoorLock::metal),
                      Codec.BOOL.fieldOf("locked").forGetter(DoorLock::locked),
                      Codec.BOOL.optionalFieldOf("alarmed", false).forGetter(DoorLock::alarmed))
                  .apply(instance, DoorLock::new));

  public static final PacketCodec<PacketByteBuf, DoorLock> PACKET_CODEC =
      PacketCodec.tuple(
          Uuids.PACKET_CODEC,
          DoorLock::id,
          LockMetal.PACKET_CODEC,
          DoorLock::metal,
          PacketCodecs.BOOL,
          DoorLock::locked,
          PacketCodecs.BOOL,
          DoorLock::alarmed,
          DoorLock::new);

  public DoorLock {
    if (id == null || metal == null) {
      throw new IllegalArgumentException("A door lock needs an id and a metal");
    }
  }

  public DoorLock(final UUID id, final LockMetal metal, final boolean locked) {
    this(id, metal, locked, false);
  }

  public static DoorLock unlockedFrom(final ItemStack lockItem) {
    if (lockItem == null || !(lockItem.getItem() instanceof LockItem item)) {
      throw new IllegalArgumentException("Only a lock item can become a door lock");
    }
    return new DoorLock(
        LockMinting.mint(lockItem), item.metal(), false, LockAlarms.isFitted(lockItem));
  }

  public DoorLock toggled() {
    return new DoorLock(id, metal, !locked, alarmed);
  }

  public ItemStack asItem() {
    final ItemStack stack = new ItemStack(LockItems.lock(metal));
    LockIdentity.stamp(stack, id);
    if (alarmed) {
      LockAlarms.fit(stack);
    }
    return stack;
  }
}
