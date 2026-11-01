package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.vault.VaultType;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

final class SurveyCharts {

  private static final String NONE_KEY = "more-doors.survey_map.none";
  private static final String CHART_KEY = "more-doors.survey_map.chart";
  private static final String MARKER = "+";
  private static final byte SCALE = 2;
  private static final int SEA_LEVEL = 64;

  private SurveyCharts() {}

  static void deliver(
      final ServerWorld world,
      final ServerPlayerEntity holder,
      final VaultType type,
      final Optional<SurveySearch.Chunk> target) {
    if (target.isEmpty()) {
      holder.sendMessage(Text.translatable(NONE_KEY), true);
      return;
    }
    if (spendSurveyMap(holder, type)) {
      final ChunkPos chunk = new ChunkPos(target.get().x(), target.get().z());
      holder.getInventory().offerOrDrop(chart(world, chunk.getCenterAtY(SEA_LEVEL), type));
    }
  }

  private static boolean spendSurveyMap(final ServerPlayerEntity holder, final VaultType type) {
    for (int slot = 0; slot < holder.getInventory().size(); slot++) {
      final ItemStack stack = holder.getInventory().getStack(slot);
      if (stack.isOf(VaultKit.surveyMap()) && SurveyMapItem.target(stack) == type) {
        stack.decrementUnlessCreative(1, holder);
        return true;
      }
    }
    return false;
  }

  private static ItemStack chart(
      final ServerWorld world, final BlockPos target, final VaultType type) {
    final ItemStack chart =
        FilledMapItem.createMap(world, target.getX(), target.getZ(), SCALE, true, true);
    FilledMapItem.fillExplorationMap(world, chart);
    MapState.addDecorationsNbt(chart, target, MARKER, MapDecorationTypes.RED_X);
    chart.set(
        DataComponentTypes.ITEM_NAME, Text.translatable(CHART_KEY, SurveyMapItem.placeName(type)));
    return chart;
  }
}
