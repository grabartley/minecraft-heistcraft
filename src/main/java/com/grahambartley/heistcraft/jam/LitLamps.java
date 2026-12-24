package com.grahambartley.heistcraft.jam;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

final class LitLamps {

  static final TagKey<Block> LAMPS =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "redstone_lamps"));
  static final int WATCHED_TICKS = 20;

  private final Map<BlockPos, Block> lit = new HashMap<>();
  private final long until;
  private final Optional<UUID> jammer;

  private LitLamps(final long until, final Optional<UUID> jammer) {
    this.until = until;
    this.jammer = jammer;
  }

  static LitLamps within(
      final BlockView world, final JamField field, final long now, final Optional<UUID> jammer) {
    final LitLamps lamps = new LitLamps(now + WATCHED_TICKS, jammer);
    BlockPos.stream(field.box())
        .filter(field::covers)
        .forEach(
            pos -> {
              final BlockState state = world.getBlockState(pos);
              if (state.isIn(LAMPS) && state.getLuminance() > 0) {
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

  Optional<UUID> jammer() {
    return jammer;
  }

  boolean done(final long now) {
    return lit.isEmpty() || now >= until;
  }
}
