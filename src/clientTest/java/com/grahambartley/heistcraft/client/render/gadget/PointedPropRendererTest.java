package com.grahambartley.heistcraft.client.render.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PointedPropRendererTest {

  @Test
  @DisplayName("a stuck harpoon points into its block, whatever speed it still reports")
  void stuckPointsIn() {
    final Vec3d heading =
        PointedPropRenderer.heading(Optional.of(new Vec3d(1, 0, 0)), new Vec3d(0, 3, 0));
    assertEquals(0.0, heading.distanceTo(new Vec3d(-1, 0, 0)));
  }

  @Test
  @DisplayName("a flying harpoon points the way it flies, and down when it has stopped")
  void flyingPointsAhead() {
    assertEquals(
        new Vec3d(0, 0, 1), PointedPropRenderer.heading(Optional.empty(), new Vec3d(0, 0, 3)));
    assertEquals(new Vec3d(0, -1, 0), PointedPropRenderer.heading(Optional.empty(), Vec3d.ZERO));
  }

  @ParameterizedTest
  @CsvSource({"1, 0, 0", "0, 1, 0", "0, -1, 0", "0, 0, -1"})
  @DisplayName("the model's tip, drawn pointing up, is turned onto the heading")
  void tipFollows(final float x, final float y, final float z) {
    final Vector3f tip =
        new Vector3f(0, 1, 0).rotate(PointedPropRenderer.pointing(new Vec3d(x, y, z)));
    assertEquals(0.0f, tip.distance(x, y, z), 1.0e-5f);
  }
}
