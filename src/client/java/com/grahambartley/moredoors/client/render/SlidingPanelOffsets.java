package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlidingPanel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class SlidingPanelOffsets {

  private SlidingPanelOffsets() {}

  public static Vec3d slide(final DoorStructure structure, final int column, final double offset) {
    return toward(structure.pocketDirectionAt(column), offset);
  }

  public static Vec3d toward(final Direction pocket, final double offset) {
    if (offset == 0.0) {
      return Vec3d.ZERO;
    }
    return new Vec3d(
        pocket.getOffsetX() * offset, pocket.getOffsetY() * offset, pocket.getOffsetZ() * offset);
  }

  public static Vec3d at(final World world, final BlockPos controller, final double tick) {
    if (world == null
        || !(world.getBlockEntity(controller) instanceof SlidingDoorBlockEntity entity)) {
      return Vec3d.ZERO;
    }
    return entity
        .structure()
        .map(structure -> slide(structure, 0, drawnOffset(entity, tick)))
        .orElse(Vec3d.ZERO);
  }

  public static double drawnOffset(final SlidingDoorBlockEntity entity, final double tick) {
    return entity
        .structure()
        .map(SlidingPanel::of)
        .map(panel -> panel.offset(LeafEasing.smooth(entity.motion().progressAt(tick))))
        .orElse(0.0);
  }
}
