package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GrenadeEntityTest {

  private static final Vec3d MOVING = new Vec3d(1.0, -2.0, 0.5);

  @ParameterizedTest
  @CsvSource({
    "UP, 0.6, 0.7, 0.3",
    "DOWN, 0.6, 0.7, 0.3",
    "EAST, -0.35, -1.2, 0.3",
    "WEST, -0.35, -1.2, 0.3",
    "NORTH, 0.6, -1.2, -0.175",
    "SOUTH, 0.6, -1.2, -0.175"
  })
  @DisplayName("a bounce turns back the speed into the face and skids the rest")
  void bounced(final Direction side, final double x, final double y, final double z) {
    final Vec3d after = GrenadeEntity.bounced(MOVING, side);

    assertEquals(x, after.x, 1.0E-9);
    assertEquals(y, after.y, 1.0E-9);
    assertEquals(z, after.z, 1.0E-9);
  }
}
