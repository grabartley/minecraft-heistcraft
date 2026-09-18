package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;

public final class ClientDoorLocks {

  private volatile Map<BlockPos, DoorLock> byPos = Map.of();

  public synchronized void receive(
      final boolean replacesEverything, final List<DoorLockEntry> entries) {
    final Map<BlockPos, DoorLock> updated =
        replacesEverything ? new LinkedHashMap<>() : new LinkedHashMap<>(byPos);
    for (final DoorLockEntry entry : entries) {
      if (entry.isRemoval()) {
        updated.remove(entry.pos());
      } else {
        updated.put(entry.pos(), entry.lock());
      }
    }
    byPos = Collections.unmodifiableMap(updated);
  }

  public Map<BlockPos, DoorLock> drawable() {
    return byPos;
  }

  public Optional<DoorLock> at(final BlockPos pos) {
    return Optional.ofNullable(byPos.get(pos));
  }

  public int size() {
    return byPos.size();
  }

  public synchronized void clear() {
    byPos = Map.of();
  }
}
