package com.grahambartley.heistcraft.vault.kit.glass;

import com.grahambartley.heistcraft.network.GlassCutPayload;
import net.minecraft.block.Block;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

record GlassCut(
    ServerPlayerEntity cutter,
    Hand hand,
    BlockPos pos,
    Block block,
    Direction side,
    float depth,
    int needed,
    int ticks) {

  static GlassCut of(
      final ServerPlayerEntity cutter,
      final Hand hand,
      final BlockHitResult hit,
      final Block block,
      final int needed) {
    final BlockPos pos = hit.getBlockPos().toImmutable();
    final Direction side = hit.getSide();
    final double depth =
        hit.getPos().getComponentAlongAxis(side.getAxis())
            - pos.getComponentAlongAxis(side.getAxis());
    return new GlassCut(cutter, hand, pos, block, side, (float) depth, needed, 0);
  }

  GlassCut advanced() {
    return new GlassCut(cutter, hand, pos, block, side, depth, needed, ticks + 1);
  }

  boolean done() {
    return ticks >= needed;
  }

  boolean abandoned() {
    return cutter.isRemoved()
        || !cutter.isAlive()
        || !cutter.isUsingItem()
        || !(cutter.getActiveItem().getItem() instanceof GlassCutterItem);
  }

  GlassCutPayload payload() {
    return new GlassCutPayload(cutter.getId(), pos, side, depth, needed, ticks);
  }
}
