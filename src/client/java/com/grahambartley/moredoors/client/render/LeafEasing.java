package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.hatch.HatchBlock;
import com.grahambartley.moredoors.hatch.VaultHatchBlock;

public final class LeafEasing {

  public static final double VAULT_UNBOLTING = 0.25;

  private LeafEasing() {}

  public static double eased(final BaseDoorBlock block, final double progress) {
    return block instanceof VaultDoorBlock ? vault(progress) : smooth(progress);
  }

  public static double ofHatch(final HatchBlock block, final double progress) {
    return block instanceof VaultHatchBlock ? vault(progress) : smooth(progress);
  }

  public static double vault(final double progress) {
    return smooth((progress - VAULT_UNBOLTING) / (1.0 - VAULT_UNBOLTING));
  }

  public static double smooth(final double progress) {
    final double clamped = Math.max(0.0, Math.min(1.0, progress));
    return clamped * clamped * (3.0 - 2.0 * clamped);
  }
}
