package com.grahambartley.heistcraft.client.render;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.SortedSet;
import net.minecraft.entity.player.BlockBreakingInfo;
import net.minecraft.util.math.BlockPos;

public final class HatchBreaking {

  private HatchBreaking() {}

  public static Optional<SortedSet<BlockBreakingInfo>> deepestAmong(
      final List<BlockPos> cells, final Long2ObjectMap<SortedSet<BlockBreakingInfo>> progress) {
    if (progress.isEmpty()) {
      return Optional.empty();
    }
    return cells.stream()
        .map(cell -> progress.get(cell.asLong()))
        .filter(Objects::nonNull)
        .filter(breakers -> !breakers.isEmpty())
        .max(Comparator.comparingInt(breakers -> breakers.last().getStage()));
  }
}
