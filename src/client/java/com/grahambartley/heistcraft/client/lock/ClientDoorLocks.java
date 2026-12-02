package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLockEntry;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;

public final class ClientDoorLocks {

  private volatile Known known = Known.NOTHING;

  public synchronized void receive(
      final boolean replacesEverything, final List<DoorLockEntry> entries) {
    final Map<BlockPos, DoorLockEntry> updated =
        replacesEverything ? new LinkedHashMap<>() : new LinkedHashMap<>(known.byAnchor());
    for (final DoorLockEntry entry : entries) {
      if (entry.isRemoval()) {
        updated.remove(entry.pos());
      } else {
        updated.put(entry.pos(), entry);
      }
    }
    known = Known.of(updated);
  }

  public Map<BlockPos, DoorLock> drawable() {
    return known.locks();
  }

  public Optional<DoorLock> at(final BlockPos pos) {
    return Optional.ofNullable(known.locks().get(pos));
  }

  public Optional<DoorLock> guarding(final BlockPos cell) {
    final Known current = known;
    return Optional.ofNullable(current.anchorByCell().get(cell))
        .map(anchor -> current.locks().get(anchor));
  }

  public int size() {
    return known.locks().size();
  }

  public synchronized void clear() {
    known = Known.NOTHING;
  }

  private record Known(
      Map<BlockPos, DoorLockEntry> byAnchor,
      Map<BlockPos, DoorLock> locks,
      Map<BlockPos, BlockPos> anchorByCell) {

    static final Known NOTHING = new Known(Map.of(), Map.of(), Map.of());

    static Known of(final Map<BlockPos, DoorLockEntry> byAnchor) {
      final Map<BlockPos, DoorLock> locks = new LinkedHashMap<>();
      final Map<BlockPos, BlockPos> anchorByCell = new HashMap<>();
      for (final DoorLockEntry entry : byAnchor.values()) {
        locks.put(entry.pos(), entry.lock());
        entry.guards().forEach(cell -> anchorByCell.put(cell, entry.pos()));
        anchorByCell.put(entry.pos(), entry.pos());
      }
      return new Known(
          Collections.unmodifiableMap(byAnchor),
          Collections.unmodifiableMap(locks),
          Collections.unmodifiableMap(anchorByCell));
    }
  }
}
