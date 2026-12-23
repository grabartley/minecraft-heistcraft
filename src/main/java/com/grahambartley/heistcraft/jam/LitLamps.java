package com.grahambartley.heistcraft.jam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

final class LitLamps {

  static final int WATCHED_TICKS = 20;

  private final Map<BlockPos, Block> lit = new HashMap<>();
  private final long until;

  private LitLamps(final long until) {
    this.until = until;
  }

  static LitLamps within(final BlockView world, final JamField field, final long now) {
    final LitLamps lamps = new LitLamps(now + WATCHED_TICKS);
    BlockPos.stream(field.box())
        .filter(field::covers)
        .forEach(
            pos -> {
              final BlockState state = world.getBlockState(pos);
              if (state.getLuminance() > 0) {
                lamps.lit.put(pos.toImmutable(), state.getBlock());
              }
            });
    return lamps;
  }

  List<BlockPos> goneOut(final BlockView world) {
    final List<BlockPos> out =
        lit.entrySet().stream()
            .filter(
                lamp -> {
                  final BlockState now = world.getBlockState(lamp.getKey());
                  return now.isOf(lamp.getValue()) && now.getLuminance() == 0;
                })
            .map(Map.Entry::getKey)
            .toList();
    out.forEach(lit::remove);
    return out;
  }

  boolean done(final long now) {
    return lit.isEmpty() || now >= until;
  }
}
