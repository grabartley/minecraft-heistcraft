package com.grahambartley.heistcraft.lock;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;

public record DoorLockEntry(BlockPos pos, DoorLock lock, List<BlockPos> guards) {

  public static final int MOST_GUARDED_CELLS = 1024;

  public static final PacketCodec<PacketByteBuf, DoorLockEntry> PACKET_CODEC =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          DoorLockEntry::pos,
          PacketCodecs.optional(DoorLock.PACKET_CODEC),
          entry -> Optional.ofNullable(entry.lock()),
          BlockPos.PACKET_CODEC.collect(PacketCodecs.toList(MOST_GUARDED_CELLS)),
          DoorLockEntry::guards,
          (pos, lock, guards) -> new DoorLockEntry(pos, lock.orElse(null), guards));

  public DoorLockEntry {
    if (pos == null) {
      throw new IllegalArgumentException("A lock entry needs a position");
    }
    pos = pos.toImmutable();
    guards = lock == null || guards == null ? List.of() : List.copyOf(guards);
  }

  public static DoorLockEntry fitted(
      final BlockPos pos, final DoorLock lock, final List<BlockPos> guards) {
    if (lock == null) {
      throw new IllegalArgumentException("A fitted entry needs the lock that was fitted");
    }
    return new DoorLockEntry(pos, lock, guards);
  }

  public static DoorLockEntry removed(final BlockPos pos) {
    return new DoorLockEntry(pos, null, List.of());
  }

  public boolean isRemoval() {
    return lock == null;
  }
}
