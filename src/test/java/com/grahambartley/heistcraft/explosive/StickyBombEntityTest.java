package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StickyBombEntityTest {

  private static final Box ZOMBIE = new Box(-0.3, 64.0, -0.3, 0.3, 65.95, 0.3);

  @ParameterizedTest(name = "a bomb at ({0}, {1}, {2}) sits on the {3} face")
  @CsvSource({
    "0.0, 65.95, 0.0, UP",
    "0.1, 64.0, -0.1, DOWN",
    "0.2, 65.0, -0.3, NORTH",
    "-0.25, 64.5, 0.3, SOUTH",
    "-0.3, 65.2, 0.1, WEST",
    "0.3, 64.2, 0.25, EAST",
    "0.31, 65.0, 0.0, EAST",
    "0.0, 65.0, 0.28, SOUTH"
  })
  @DisplayName("a bomb stuck to a mob faces out of the side of its box it landed nearest")
  void faceOf(final double x, final double y, final double z, final Direction face) {
    assertEquals(face, StickyBombEntity.faceOf(ZOMBIE, new Vec3d(x, y, z)));
  }
}
