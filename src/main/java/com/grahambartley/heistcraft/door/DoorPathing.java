package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.registry.tag.BlockTags;

public final class DoorPathing {

  private DoorPathing() {}

  public static PathNodeType nodeFor(final BlockState state, final PathNodeType found) {
    return found == PathNodeType.DOOR_WOOD_CLOSED
            && state.getBlock() instanceof BaseDoorBlock
            && !state.isIn(BlockTags.MOB_INTERACTABLE_DOORS)
        ? PathNodeType.BLOCKED
        : found;
  }
}
