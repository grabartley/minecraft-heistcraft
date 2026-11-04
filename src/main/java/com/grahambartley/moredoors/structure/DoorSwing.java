package com.grahambartley.moredoors.structure;

import java.util.List;
import net.minecraft.util.math.BlockPos;

public record DoorSwing(BlockPos key, long startTick, List<SwingLeaf> leaves) {

  public DoorSwing {
    leaves = List.copyOf(leaves);
  }

  public int ticks() {
    return leaves.stream().mapToInt(SwingLeaf::ticks).max().orElse(0);
  }

  public boolean isEmpty() {
    return leaves.isEmpty();
  }
}
