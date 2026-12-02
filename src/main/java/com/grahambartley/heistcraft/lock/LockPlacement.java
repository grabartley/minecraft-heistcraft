package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.block.DrawbridgeDoorBlock;
import com.grahambartley.heistcraft.block.PartingDoorBlock;
import com.grahambartley.heistcraft.block.RisingDoorBlock;
import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.block.SlidingPanelShapes;
import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.structure.DoorHinges;
import com.grahambartley.heistcraft.structure.SlidingPanel;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class LockPlacement {

  public static final double HANDLE_HEIGHT = 1.0;
  public static final double EDGE_INSET = 0.25;
  public static final double SLIDING_EDGE_INSET = SlidingPanel.EDGE_LEFT_SHOWING / 2.0;
  public static final double RISING_LOCK_HEIGHT = 3.0 / 16.0;
  public static final double LEAF_THICKNESS = 3.0 / 16.0;
  public static final double FACE_CLEARANCE = 0.03;
  public static final double LEAF_FRONT_DEPTH = 1.0 - LEAF_THICKNESS;
  public static final double LEAF_BACK_DEPTH = 1.0;

  private LockPlacement() {}

  public static Direction openingDirection(final Direction facing, final DoorHinge hinge) {
    final Direction width = DoorOrientation.widthDirection(facing);
    return hinge == DoorHinges.hingedAtFirstColumn(facing) ? width : width.getOpposite();
  }

  public static Vec3d offsetFrom(
      final Direction facing, final DoorHinge hinge, final int leafWidth) {
    return offsetFrom(facing, hinge, leafWidth, LockFace.FRONT);
  }

  public static Vec3d offsetFrom(
      final Direction facing, final DoorHinge hinge, final int leafWidth, final LockFace face) {
    return offsetFrom(
        facing, hinge, leafWidth, face, EDGE_INSET, LEAF_FRONT_DEPTH, LEAF_BACK_DEPTH);
  }

  public static Vec3d offsetFor(final BlockState state, final int leafWidth, final LockFace face) {
    final Direction facing = state.get(DoorBlock.FACING);
    final DoorHinge hinge = state.get(DoorBlock.HINGE);
    if (state.getBlock() instanceof DrawbridgeDoorBlock) {
      return offsetOnDrawbridge(facing, hinge, leafWidth, face);
    }
    if (state.getBlock() instanceof PartingDoorBlock) {
      return offsetOnPartingPanel(facing, hinge, leafWidth, face);
    }
    if (state.getBlock() instanceof RisingDoorBlock) {
      return offsetOnRisingPanel(facing, hinge, leafWidth, face);
    }
    if (state.getBlock() instanceof SlidingDoorBlock) {
      return offsetOnSlidingPanel(facing, hinge, leafWidth, face);
    }
    if (state.getBlock() instanceof CamouflageDoorBlock) {
      return offsetOnCamouflage(facing, hinge, leafWidth, face, state.get(DoorBlock.OPEN));
    }
    return offsetFrom(facing, hinge, leafWidth, face);
  }

  public static double leafThickness(final BlockState state) {
    return state.getBlock() instanceof CamouflageDoorBlock
        ? CamouflageDoorBlock.LEAF_THICKNESS
        : LEAF_THICKNESS;
  }

  public static Vec3d offsetOnCamouflage(
      final Direction facing,
      final DoorHinge hinge,
      final int leafWidth,
      final LockFace face,
      final boolean open) {
    final double front = open ? 1.0 - CamouflageDoorBlock.LEAF_THICKNESS : 0.0;
    return offsetFrom(facing, hinge, leafWidth, face, EDGE_INSET, front, LEAF_BACK_DEPTH);
  }

  public static Vec3d offsetOnSlidingPanel(
      final Direction facing, final DoorHinge hinge, final int leafWidth, final LockFace face) {
    return offsetFrom(
        facing,
        hinge,
        leafWidth,
        face,
        SLIDING_EDGE_INSET,
        SlidingPanelShapes.PANEL_NEAR,
        SlidingPanelShapes.PANEL_FAR);
  }

  public static Vec3d offsetOnDrawbridge(
      final Direction facing, final DoorHinge hinge, final int doorWidth, final LockFace face) {
    requireLeaf(doorWidth);
    return placed(
        facing,
        hinge,
        (doorWidth - 1) / 2.0,
        HANDLE_HEIGHT,
        proudFor(face, 0.0, DrawbridgeDoorBlock.THICKNESS));
  }

  public static Vec3d offsetOnPartingPanel(
      final Direction facing, final DoorHinge hinge, final int doorWidth, final LockFace face) {
    requireLeaf(doorWidth);
    return placed(
        facing,
        hinge,
        doorWidth / 2.0 - 0.5 - SLIDING_EDGE_INSET,
        HANDLE_HEIGHT,
        proudFor(face, SlidingPanelShapes.PANEL_NEAR, SlidingPanelShapes.PANEL_FAR));
  }

  public static Vec3d offsetOnRisingPanel(
      final Direction facing, final DoorHinge hinge, final int leafWidth, final LockFace face) {
    requireLeaf(leafWidth);
    return placed(
        facing,
        hinge,
        (leafWidth - 1) / 2.0,
        RISING_LOCK_HEIGHT,
        proudFor(face, SlidingPanelShapes.PANEL_NEAR, SlidingPanelShapes.PANEL_FAR));
  }

  public static Vec3d offsetFrom(
      final Direction facing,
      final DoorHinge hinge,
      final int leafWidth,
      final LockFace face,
      final double edgeInset,
      final double frontDepth,
      final double backDepth) {
    requireLeaf(leafWidth);
    return placed(
        facing,
        hinge,
        leafWidth - 0.5 - edgeInset,
        HANDLE_HEIGHT,
        proudFor(face, frontDepth, backDepth));
  }

  private static void requireLeaf(final int leafWidth) {
    if (leafWidth < 1) {
      throw new IllegalArgumentException("A leaf carrying a lock is at least one block wide");
    }
  }

  private static Vec3d placed(
      final Direction facing,
      final DoorHinge hinge,
      final double along,
      final double height,
      final double proud) {
    final Direction opening = openingDirection(facing, hinge);
    return new Vec3d(
        0.5 + opening.getOffsetX() * along + facing.getOffsetX() * proud,
        height,
        0.5 + opening.getOffsetZ() * along + facing.getOffsetZ() * proud);
  }

  static double proudFor(final LockFace face, final double frontDepth, final double backDepth) {
    return face == LockFace.FRONT
        ? 0.5 - (frontDepth - FACE_CLEARANCE)
        : 0.5 - (backDepth + FACE_CLEARANCE);
  }
}
