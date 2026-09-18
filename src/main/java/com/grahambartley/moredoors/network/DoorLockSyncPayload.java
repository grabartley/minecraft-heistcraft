package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record DoorLockSyncPayload(boolean replacesEverything, List<DoorLockEntry> entries)
    implements CustomPayload {

  public static final CustomPayload.Id<DoorLockSyncPayload> ID =
      new CustomPayload.Id<>(Identifier.of(MoreDoors.MOD_ID, "sync_door_locks"));

  public static final PacketCodec<PacketByteBuf, DoorLockSyncPayload> CODEC =
      PacketCodec.tuple(
          PacketCodecs.BOOL,
          DoorLockSyncPayload::replacesEverything,
          DoorLockEntry.PACKET_CODEC.collect(PacketCodecs.toList()),
          DoorLockSyncPayload::entries,
          DoorLockSyncPayload::new);

  public DoorLockSyncPayload {
    entries = List.copyOf(entries);
  }

  public static DoorLockSyncPayload snapshot(final List<DoorLockEntry> entries) {
    return new DoorLockSyncPayload(true, entries);
  }

  public static DoorLockSyncPayload delta(final DoorLockEntry entry) {
    return new DoorLockSyncPayload(false, List.of(entry));
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
