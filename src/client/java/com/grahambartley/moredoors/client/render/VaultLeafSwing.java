package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.entity.VaultDoorBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.World;
import org.joml.Vector3f;

public record VaultLeafSwing(Vec3d pivot, float degreesWhenOpen, int width) {

  public static final float QUARTER_TURN = 90.0f;

  public static List<VaultLeafSwing> of(final VaultDoorBlock block, final DoorStructure structure) {
    final List<VaultLeafSwing> leaves = new ArrayList<>(2);
    final int count = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < count; leaf++) {
      leaves.add(ofLeaf(block, structure, leaf));
    }
    return leaves;
  }

  public static Optional<VaultLeafSwing> firstLeafAt(final World world, final BlockPos origin) {
    if (world == null
        || !(world.getBlockEntity(origin) instanceof VaultDoorBlockEntity entity)
        || !(entity.getCachedState().getBlock() instanceof VaultDoorBlock block)) {
      return Optional.empty();
    }
    return entity.structure().map(structure -> of(block, structure).get(0));
  }

  public static double progressAt(final World world, final BlockPos origin, final double tick) {
    return world != null && world.getBlockEntity(origin) instanceof VaultDoorBlockEntity entity
        ? entity.motion().progressAt(tick)
        : 0.0;
  }

  private static VaultLeafSwing ofLeaf(
      final VaultDoorBlock block, final DoorStructure structure, final int leaf) {
    final int hingeColumn = structure.hingeColumn(leaf);
    final BlockState closed =
        DoorStructurePlacer.stateFor(block, structure, hingeColumn, 0).with(DoorBlock.OPEN, false);
    final Box shut =
        closed.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox();
    final Box swung =
        closed
            .with(DoorBlock.OPEN, true)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getBoundingBox();
    final Vec3d corner = shut.intersection(swung).getCenter();
    final Vec3d pivot =
        Vec3d.of(structure.posAt(hingeColumn, 0).subtract(structure.origin()))
            .add(corner.x, 0.0, corner.z);
    final Vec3d local = new Vec3d(corner.x, 0.0, corner.z);
    final Vec3d from = shut.getCenter().subtract(local);
    final Vec3d to = swung.getCenter().subtract(local);
    final float degrees =
        turned(from, QUARTER_TURN).distanceTo(to) <= turned(from, -QUARTER_TURN).distanceTo(to)
            ? QUARTER_TURN
            : -QUARTER_TURN;
    return new VaultLeafSwing(pivot, degrees, structure.leafWidth(leaf));
  }

  public static Vec3d turned(final Vec3d point, final float degrees) {
    final Vector3f turned =
        RotationAxis.POSITIVE_Y
            .rotationDegrees(degrees)
            .transform(new Vector3f((float) point.x, (float) point.y, (float) point.z));
    return new Vec3d(turned.x(), turned.y(), turned.z());
  }

  public float degreesAt(final double progress) {
    return (float) (degreesWhenOpen * Math.max(0.0, Math.min(1.0, progress)));
  }

  public Vec3d swing(final Vec3d point, final double progress) {
    return turned(point.subtract(pivot), degreesAt(progress)).add(pivot);
  }
}
