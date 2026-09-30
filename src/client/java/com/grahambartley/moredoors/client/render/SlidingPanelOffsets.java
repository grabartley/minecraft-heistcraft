package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class SlidingPanelOffsets {

  private SlidingPanelOffsets() {}

  public static Vec3d slide(final DoorStructure structure, final double offset) {
    final Direction pocket = structure.pocketDirection();
    return new Vec3d(pocket.getOffsetX() * offset, 0.0, pocket.getOffsetZ() * offset);
  }

  public static Vec3d at(final World world, final BlockPos controller, final double tick) {
    if (world == null
        || !(world.getBlockState(controller).getBlock() instanceof SlidingDoorBlock)
        || !(world.getBlockEntity(controller) instanceof SlidingDoorBlockEntity entity)) {
      return Vec3d.ZERO;
    }
    return entity
        .structure()
        .map(structure -> slide(structure, entity.offsetAt(tick)))
        .orElse(Vec3d.ZERO);
  }
}
