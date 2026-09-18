package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;

public final class ClientDoorLocks {

  private final Long2ObjectMap<DoorLock> byPackedPos = new Long2ObjectOpenHashMap<>();

  public synchronized void receive(
      final boolean replacesEverything, final List<DoorLockEntry> entries) {
    if (replacesEverything) {
      byPackedPos.clear();
    }
    for (final DoorLockEntry entry : entries) {
      if (entry.isRemoval()) {
        byPackedPos.remove(entry.pos().asLong());
      } else {
        byPackedPos.put(entry.pos().asLong(), entry.lock());
      }
    }
  }

  public synchronized Optional<DoorLock> at(final BlockPos pos) {
    return Optional.ofNullable(byPackedPos.get(pos.asLong()));
  }

  public synchronized List<DoorLockEntry> snapshot() {
    return byPackedPos.long2ObjectEntrySet().stream()
        .map(entry -> new DoorLockEntry(BlockPos.fromLong(entry.getLongKey()), entry.getValue()))
        .toList();
  }

  public synchronized int size() {
    return byPackedPos.size();
  }

  public synchronized void clear() {
    byPackedPos.clear();
  }
}
