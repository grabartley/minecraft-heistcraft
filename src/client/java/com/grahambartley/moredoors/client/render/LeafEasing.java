package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.VaultSwing;
import com.grahambartley.moredoors.hatch.VaultHatchBlock;
import net.minecraft.block.Block;

public final class LeafEasing {

  private LeafEasing() {}

  public static double eased(final Block block, final double progress) {
    return block instanceof VaultDoorBlock || block instanceof VaultHatchBlock
        ? vault(progress)
        : MotionClips.of(block).fractionAt(progress);
  }

  public static double vault(final double progress) {
    return heavy((progress - VaultSwing.LEAF_STARTS) / (1.0 - VaultSwing.LEAF_STARTS));
  }

  public static double heavy(final double progress) {
    final double clamped = Math.max(0.0, Math.min(1.0, progress));
    return clamped * clamped * clamped * (clamped * (clamped * 6.0 - 15.0) + 10.0);
  }

  public static double smooth(final double progress) {
    final double clamped = Math.max(0.0, Math.min(1.0, progress));
    return clamped * clamped * (3.0 - 2.0 * clamped);
  }
}
