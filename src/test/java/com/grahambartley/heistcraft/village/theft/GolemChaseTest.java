package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.UUID;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GolemChaseTest {

  private static final Village VILLAGE = new Village(7L, new BlockBox(0, 60, 0, 99, 79, 49));
  private static final Vec3d INSIDE = new Vec3d(50, 70, 25);

  private static GolemChase chase() {
    return new GolemChase(World.OVERWORLD, VILLAGE, new UUID(0L, 1L), 100L);
  }

  @ParameterizedTest
  @CsvSource({"1299,-63,false", "1300,50,true", "100,-63.9,false", "100,-64,true"})
  @DisplayName("golems chase for 60 seconds, or until the thief is 64 blocks from the village")
  void over(final long now, final double x, final boolean over) {
    assertEquals(over, chase().isOver(now, new Vec3d(x, 70, 25)));
  }

  @Test
  @DisplayName("being caught again gives the chase its 60 seconds back")
  void restarted() {
    final GolemChase chase = chase();
    chase.restart(1000L);
    assertFalse(chase.isOver(2199L, INSIDE));
    assertTrue(chase.isOver(2200L, INSIDE));
  }

  @Test
  @DisplayName("the thief is told of the golems once a chase")
  void toldOnce() {
    final GolemChase chase = chase();
    assertTrue(chase.tellOnce());
    assertFalse(chase.tellOnce());
  }
}
