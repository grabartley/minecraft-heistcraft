package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.LeafOpening;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Quaternionf;

public record LeafSwing(LeafOpening opening, int width) {

  public static List<LeafSwing> of(final BaseDoorBlock block, final DoorStructure structure) {
    final List<LeafSwing> leaves = new ArrayList<>(2);
    final int count = structure.leafCount();
    for (int leaf = 0; leaf < count; leaf++) {
      leaves.add(ofLeaf(block, structure, leaf));
    }
    return leaves;
  }

  public static Optional<LeafSwing> firstLeafAt(final World world, final BlockPos origin) {
    if (world == null
        || !(world.getBlockEntity(origin) instanceof AnimatedLeafBlockEntity entity)
        || !(entity.getCachedState().getBlock() instanceof BaseDoorBlock block)
        || !(block instanceof AnimatedLeafDoor)) {
      return Optional.empty();
    }
    return entity.structure().map(structure -> of(block, structure).get(0));
  }

  public static double progressAt(final World world, final BlockPos origin, final double tick) {
    return world != null
            && world.getBlockEntity(origin) instanceof AnimatedLeafBlockEntity entity
            && entity.getCachedState().getBlock() instanceof BaseDoorBlock block
        ? LeafEasing.eased(block, entity.motion().progressAt(tick))
        : 0.0;
  }

  private static LeafSwing ofLeaf(
      final BaseDoorBlock block, final DoorStructure structure, final int leaf) {
    return new LeafSwing(LeafOpening.of(block, structure, leaf), structure.leafWidth(leaf));
  }

  public float degreesAt(final double progress) {
    return (float) (opening.degreesWhenOpen() * Math.max(0.0, Math.min(1.0, progress)));
  }

  public Quaternionf rotationAt(final double progress) {
    return opening.hinge().rotation(degreesAt(progress));
  }

  public Vec3d swing(final Vec3d point, final double progress) {
    return opening.hinge().turned(point, degreesAt(progress));
  }

  public void turn(final MatrixStack matrices, final double progress) {
    HingeMatrices.turn(matrices, opening.hinge(), degreesAt(progress));
  }
}
