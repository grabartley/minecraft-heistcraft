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

  private static GolemChase chase() {
    return new GolemChase(World.OVERWORLD, VILLAGE, new UUID(0L, 1L), 100L);
  }

  @ParameterizedTest
  @CsvSource({"100,false", "1299,false", "1300,true"})
  @DisplayName("golems chase for 60 seconds")
  void over(final long now, final boolean over) {
    assertEquals(over, chase().isOver(now));
  }

  @ParameterizedTest
  @CsvSource({"50,false", "-63.9,false", "-64,true", "163.9,false", "164,true"})
  @DisplayName("a thief 64 blocks from the village has got away")
  void escaped(final double x, final boolean escaped) {
    assertEquals(escaped, chase().isEscapedBy(new Vec3d(x, 70, 25)));
  }

  @Test
  @DisplayName("being caught again gives the chase its 60 seconds back")
  void restarted() {
    final GolemChase chase = chase();
    chase.restart(1000L);
    assertFalse(chase.isOver(2199L));
    assertTrue(chase.isOver(2200L));
  }

  @Test
  @DisplayName("the thief is told of the golems once a chase")
  void toldOnce() {
    final GolemChase chase = chase();
    assertTrue(chase.tellOnce());
    assertFalse(chase.tellOnce());
  }
}
