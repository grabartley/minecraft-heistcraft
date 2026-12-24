package com.grahambartley.heistcraft.vault.kit.glass;

import com.grahambartley.heistcraft.network.GlassCutPayload;
import net.minecraft.block.Block;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

record GlassCut(
    ServerPlayerEntity cutter, Hand hand, BlockPos pos, Block block, Direction side, float depth) {

  static GlassCut of(
      final ServerPlayerEntity cutter,
      final Hand hand,
      final BlockHitResult hit,
      final Block block) {
    final BlockPos pos = hit.getBlockPos().toImmutable();
    final Direction side = hit.getSide();
    final double depth =
        hit.getPos().getComponentAlongAxis(side.getAxis())
            - pos.getComponentAlongAxis(side.getAxis());
    return new GlassCut(cutter, hand, pos, block, side, (float) depth);
  }

  boolean abandoned() {
    return cutter.isRemoved()
        || !cutter.isAlive()
        || !cutter.isUsingItem()
        || !(cutter.getActiveItem().getItem() instanceof GlassCutterItem);
  }

  GlassCutPayload payload(final int needed, final int ticks) {
    return new GlassCutPayload(cutter.getId(), pos, side, depth, needed, ticks);
  }
}
