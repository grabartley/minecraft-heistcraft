package com.grahambartley.heistcraft.client.camouflage;

import com.grahambartley.heistcraft.camouflage.CamouflageCell;
import com.grahambartley.heistcraft.camouflage.CamouflageEntry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public final class ClientCamouflage {

  private volatile Known known = Known.NOTHING;

  public record Cell(BlockState look, BlockPos closed) {}

  public synchronized Set<BlockPos> receive(
      final boolean replacesEverything, final List<CamouflageEntry> entries) {
    final Set<BlockPos> changed = new HashSet<>();
    final Map<BlockPos, CamouflageEntry> updated =
        replacesEverything ? new HashMap<>() : new HashMap<>(known.byOrigin());
    if (replacesEverything) {
      known.byOrigin().values().forEach(entry -> collectCells(entry, changed));
    }
    for (final CamouflageEntry entry : entries) {
      final CamouflageEntry previous =
          entry.isRemoval() ? updated.remove(entry.origin()) : updated.put(entry.origin(), entry);
      if (previous != null) {
        collectCells(previous, changed);
      }
      collectCells(entry, changed);
    }
    known = Known.of(updated);
    return changed;
  }

  public Optional<Cell> at(final BlockPos pos) {
    return Optional.ofNullable(known.byCell().get(pos));
  }

  public synchronized void clear() {
    known = Known.NOTHING;
  }

  private static void collectCells(final CamouflageEntry entry, final Set<BlockPos> into) {
    for (final CamouflageCell cell : entry.cells()) {
      into.add(cell.closed());
      into.add(cell.open());
    }
  }

  private record Known(Map<BlockPos, CamouflageEntry> byOrigin, Map<BlockPos, Cell> byCell) {

    static final Known NOTHING = new Known(Map.of(), Map.of());

    static Known of(final Map<BlockPos, CamouflageEntry> byOrigin) {
      final Map<BlockPos, Cell> byCell = new HashMap<>();
      for (final CamouflageEntry entry : byOrigin.values()) {
        for (final CamouflageCell cell : entry.cells()) {
          final Cell drawn = new Cell(cell.look(), cell.closed());
          byCell.put(cell.closed(), drawn);
          byCell.put(cell.open(), drawn);
        }
      }
      return new Known(Map.copyOf(byOrigin), Map.copyOf(byCell));
    }
  }
}
