package com.grahambartley.heistcraft.vault.kit;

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

  private static final String CHART_KEY = "heistcraft.survey_map.chart";
  private static final String MARKER = "+";
  private static final byte SCALE = 2;
  private static final int SEA_LEVEL = 64;

  private SurveyCharts() {}

  static void deliver(
      final ServerWorld world,
      final ServerPlayerEntity holder,
      final SurveyTarget target,
      final Optional<SurveySearch.Chunk> found) {
    if (found.isEmpty()) {
      holder.sendMessage(Text.translatable(target.noneKey()), true);
      return;
    }
    if (spendSurveyMap(holder, target)) {
      final ChunkPos chunk = new ChunkPos(found.get().x(), found.get().z());
      holder.getInventory().offerOrDrop(chart(world, chunk.getCenterAtY(SEA_LEVEL), target));
    }
  }

  private static boolean spendSurveyMap(
      final ServerPlayerEntity holder, final SurveyTarget target) {
    for (int slot = 0; slot < holder.getInventory().size(); slot++) {
      final ItemStack stack = holder.getInventory().getStack(slot);
      if (stack.isOf(VaultKit.surveyMap()) && SurveyMapItem.target(stack).equals(target)) {
        stack.decrementUnlessCreative(1, holder);
        return true;
      }
    }
    return false;
  }

  private static ItemStack chart(
      final ServerWorld world, final BlockPos place, final SurveyTarget target) {
    final ItemStack chart =
        FilledMapItem.createMap(world, place.getX(), place.getZ(), SCALE, true, true);
    FilledMapItem.fillExplorationMap(world, chart);
    MapState.addDecorationsNbt(chart, place, MARKER, MapDecorationTypes.RED_X);
    chart.set(
        DataComponentTypes.ITEM_NAME,
        Text.translatable(CHART_KEY, SurveyMapItem.placeName(target)));
    return chart;
  }
}
