package com.grahambartley.heistcraft.vault.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultDecorBlockTest {

  private static final double[] BOARD = {1, 3, 14, 15, 14, 16};

  @ParameterizedTest
  @CsvSource({
    "NORTH, 0.0625, 0.9375, 0.875, 1.0",
    "EAST, 0.0, 0.125, 0.0625, 0.9375",
    "SOUTH, 0.0625, 0.9375, 0.0, 0.125",
    "WEST, 0.875, 1.0, 0.0625, 0.9375"
  })
  void aBoardStaysAgainstTheWallItIsTurnedTo(
      final Direction facing,
      final double minX,
      final double maxX,
      final double minZ,
      final double maxZ) {
    final Box box = VaultDecorBlock.turned(BOARD, facing).getBoundingBox();
    assertEquals(minX, box.minX, 1.0e-6);
    assertEquals(maxX, box.maxX, 1.0e-6);
    assertEquals(minZ, box.minZ, 1.0e-6);
    assertEquals(maxZ, box.maxZ, 1.0e-6);
  }
}
