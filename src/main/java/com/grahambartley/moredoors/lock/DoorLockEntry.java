package com.grahambartley.moredoors.lock;

import java.util.Optional;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;

public record DoorLockEntry(BlockPos pos, DoorLock lock) {

  public static final PacketCodec<PacketByteBuf, DoorLockEntry> PACKET_CODEC =
      PacketCodec.tuple(
          BlockPos.PACKET_CODEC,
          DoorLockEntry::pos,
          PacketCodecs.optional(DoorLock.PACKET_CODEC),
          entry -> Optional.ofNullable(entry.lock()),
          (pos, lock) -> new DoorLockEntry(pos, lock.orElse(null)));

  public DoorLockEntry {
    if (pos == null) {
      throw new IllegalArgumentException("A lock entry needs a position");
    }
  }

  public boolean isRemoval() {
    return lock == null;
  }
}
