package com.grahambartley.moredoors.structure;

import java.util.List;
import net.minecraft.util.math.BlockPos;

public record DoorSwing(BlockPos key, List<SwingLeaf> leaves) {

  public DoorSwing {
    leaves = List.copyOf(leaves);
  }

  public boolean isEmpty() {
    return leaves.isEmpty();
  }
}
