package com.grahambartley.heistcraft.gametest;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class WaterTank {

  private static final BlockPos GLASS_FROM = new BlockPos(3, 3, 2);
  private static final BlockPos GLASS_TO = new BlockPos(5, 6, 8);
  private static final BlockPos WATER_FROM = new BlockPos(4, 4, 3);
  private static final BlockPos WATER_TO = new BlockPos(4, 5, 7);
  private static final Vec3d SLOW_SWIM = new Vec3d(0.0, 0.0, 0.5);

  private WaterTank() {}

  public static void sendThrough(final TestContext context, final Entity prop) {
    BlockPos.stream(GLASS_FROM, GLASS_TO).forEach(pos -> context.setBlockState(pos, Blocks.GLASS));
    BlockPos.stream(WATER_FROM, WATER_TO).forEach(pos -> context.setBlockState(pos, Blocks.WATER));
    prop.setPosition(context.getAbsolute(Vec3d.ofCenter(WATER_FROM.up())));
    prop.setVelocity(SLOW_SWIM);
  }
}
