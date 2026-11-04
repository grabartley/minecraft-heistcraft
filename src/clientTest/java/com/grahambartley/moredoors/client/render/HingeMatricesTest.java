package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.structure.Hinge;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HingeMatricesTest {

  private static final double EPSILON = 1.0e-5;

  static Vec3d drawnAt(final MatrixStack matrices, final Vec3d point) {
    final Vector4f moved =
        matrices
            .peek()
            .getPositionMatrix()
            .transform(new Vector4f((float) point.x, (float) point.y, (float) point.z, 1.0f));
    return new Vec3d(moved.x(), moved.y(), moved.z());
  }

  @ParameterizedTest
  @CsvSource({"90, 2.0, 0.0, 1.0", "-90, 2.0, 0.0, 3.0", "180, 1.0, 0.0, 2.0", "0, 3.0, 0.0, 2.0"})
  @DisplayName("drawing turns a point about the hinge's pivot, not about the origin")
  void turnsAboutThePivot(final float degrees, final double x, final double y, final double z) {
    final MatrixStack matrices = new MatrixStack();

    HingeMatrices.turn(matrices, new Hinge(new Vec3d(2.0, 0.0, 2.0), Direction.Axis.Y), degrees);

    final Vec3d drawn = drawnAt(matrices, new Vec3d(3.0, 0.0, 2.0));
    assertTrue(drawn.distanceTo(new Vec3d(x, y, z)) < EPSILON, drawn.toString());
  }
}
