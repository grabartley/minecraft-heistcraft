package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import net.minecraft.entity.player.BlockBreakingInfo;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HatchBreakingTest {

  private static final BlockPos CONTROLLER = new BlockPos(1, 64, 1);
  private static final BlockPos FAR_CELL = new BlockPos(2, 64, 1);
  private static final BlockPos ELSEWHERE = new BlockPos(9, 64, 9);
  private static final List<BlockPos> CELLS = List.of(CONTROLLER, FAR_CELL);

  private static SortedSet<BlockBreakingInfo> breaking(final BlockPos pos, final int stage) {
    final BlockBreakingInfo info = new BlockBreakingInfo(1, pos);
    info.setStage(stage);
    final SortedSet<BlockBreakingInfo> breakers = new TreeSet<>();
    breakers.add(info);
    return breakers;
  }

  @Test
  @DisplayName("mining any cell of the hatch counts, not only the one holding the block entity")
  void anyCellCounts() {
    final Long2ObjectMap<SortedSet<BlockBreakingInfo>> progress = new Long2ObjectOpenHashMap<>();
    progress.put(FAR_CELL.asLong(), breaking(FAR_CELL, 4));

    assertEquals(4, HatchBreaking.deepestAmong(CELLS, progress).orElseThrow().last().getStage());
  }

  @Test
  @DisplayName("two players on two cells show the deeper crack")
  void theDeepestCrackWins() {
    final Long2ObjectMap<SortedSet<BlockBreakingInfo>> progress = new Long2ObjectOpenHashMap<>();
    progress.put(CONTROLLER.asLong(), breaking(CONTROLLER, 2));
    progress.put(FAR_CELL.asLong(), breaking(FAR_CELL, 7));

    assertEquals(7, HatchBreaking.deepestAmong(CELLS, progress).orElseThrow().last().getStage());
  }

  @Test
  @DisplayName("mining something else leaves the hatch whole")
  void otherBlocksDoNotCrackIt() {
    final Long2ObjectMap<SortedSet<BlockBreakingInfo>> progress = new Long2ObjectOpenHashMap<>();
    progress.put(ELSEWHERE.asLong(), breaking(ELSEWHERE, 9));

    assertTrue(HatchBreaking.deepestAmong(CELLS, progress).isEmpty());
  }
}
