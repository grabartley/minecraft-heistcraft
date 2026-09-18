package com.grahambartley.moredoors.lock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;

public record DoorLock(UUID id, LockMetal metal, boolean locked) {

  public static final Codec<DoorLock> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("id").forGetter(DoorLock::id),
                      LockMetal.CODEC.fieldOf("metal").forGetter(DoorLock::metal),
                      Codec.BOOL.fieldOf("locked").forGetter(DoorLock::locked))
                  .apply(instance, DoorLock::new));

  public static final PacketCodec<PacketByteBuf, DoorLock> PACKET_CODEC =
      PacketCodec.tuple(
          Uuids.PACKET_CODEC,
          DoorLock::id,
          PacketCodecs.STRING.xmap(DoorLock::metalNamed, LockMetal::metal),
          DoorLock::metal,
          PacketCodecs.BOOL,
          DoorLock::locked,
          DoorLock::new);

  public DoorLock {
    if (id == null || metal == null) {
      throw new IllegalArgumentException("A door lock needs an id and a metal");
    }
  }

  public static DoorLock unlockedFrom(final ItemStack lockItem) {
    if (lockItem == null || !(lockItem.getItem() instanceof LockItem item)) {
      throw new IllegalArgumentException("Only a lock item can become a door lock");
    }
    return new DoorLock(LockMinting.mint(lockItem), item.metal(), false);
  }

  public DoorLock toggled() {
    return new DoorLock(id, metal, !locked);
  }

  public ItemStack asItem() {
    final ItemStack stack = new ItemStack(LockItems.lock(metal));
    LockIdentity.stamp(stack, id);
    return stack;
  }

  private static LockMetal metalNamed(final String name) {
    return LockMetal.byMetal(name)
        .orElseThrow(() -> new IllegalArgumentException("Unknown lock metal: " + name));
  }
}
