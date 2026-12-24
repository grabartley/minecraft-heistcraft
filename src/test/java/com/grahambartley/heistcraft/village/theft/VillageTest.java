package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VillageTest {

  private static final Village VILLAGE = new Village(7L, new BlockBox(0, 60, 0, 99, 79, 49));

  @ParameterizedTest
  @CsvSource({
    "50,70,25,0",
    "100,80,50,0",
    "-32,70,25,32",
    "132,70,25,32",
    "50,28,25,32",
    "50,70,82,32",
    "-3,70,-4,5"
  })
  @DisplayName("distance is to the nearest side of the bounds")
  void distance(final double x, final double y, final double z, final double away) {
    assertEquals(away, VILLAGE.distanceTo(new Vec3d(x, y, z)), 1.0E-9);
  }

  @ParameterizedTest
  @CsvSource({"50,true", "-32,true", "-32.1,false", "132,true", "132.1,false"})
  @DisplayName("a village's own are those within 32 blocks of its bounds")
  void owns(final double x, final boolean own) {
    assertEquals(own, VILLAGE.owns(new Vec3d(x, 70, 25)));
  }
}
