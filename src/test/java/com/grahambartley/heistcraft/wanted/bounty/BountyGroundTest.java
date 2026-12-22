package com.grahambartley.heistcraft.wanted.bounty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class BountyGroundTest {

  private static final BlockPos PLAYER = new BlockPos(100, 70, -40);

  @ParameterizedTest
  @CsvSource({"63,0,false", "64,0,true", "0,-96,true", "0,97,false", "60,60,true", "70,70,false"})
  @DisplayName("a party spawns 64 to 96 blocks across from the player")
  void ring(final int x, final int z, final boolean allowed) {
    assertEquals(allowed, BountyGround.isInRing(PLAYER, PLAYER.add(x, 30, z)));
  }

  @ParameterizedTest
  @CsvSource({"47,0,false", "48,0,true", "30,30,false", "35,35,true"})
  @DisplayName("a party keeps 48 blocks from where the player respawns")
  void home(final int x, final int z, final boolean allowed) {
    assertEquals(allowed, BountyGround.keepsFromHome(PLAYER, PLAYER.add(x, 0, z)));
  }

  static Stream<Arguments> worlds() {
    return Stream.of(
        Arguments.of(World.OVERWORLD, Difficulty.EASY, true),
        Arguments.of(World.OVERWORLD, Difficulty.HARD, true),
        Arguments.of(World.OVERWORLD, Difficulty.PEACEFUL, false),
        Arguments.of(World.NETHER, Difficulty.HARD, false),
        Arguments.of(World.END, Difficulty.HARD, false));
  }

  @ParameterizedTest
  @MethodSource("worlds")
  @DisplayName("no party comes in the Nether, the End or on Peaceful")
  void allows(final RegistryKey<World> world, final Difficulty difficulty, final boolean allowed) {
    assertEquals(allowed, BountyGround.allows(world, difficulty));
  }

  @Test
  @DisplayName("a respawn point only keeps parties away in its own dimension")
  void homeIn() {
    final GlobalPos respawn = GlobalPos.create(World.OVERWORLD, PLAYER);
    assertEquals(Optional.of(PLAYER), BountyGround.homeIn(World.OVERWORLD, respawn));
    assertEquals(Optional.empty(), BountyGround.homeIn(World.NETHER, respawn));
  }

  @ParameterizedTest
  @ValueSource(longs = {1L, 2L, 3L, 4L})
  @DisplayName("every spot it tries is on the ring, give or take the block it rounds to")
  void tries(final long seed) {
    final Random random = Random.create(seed);
    for (int attempt = 0; attempt < 200; attempt++) {
      final BlockPos spot = BountyGround.inRing(PLAYER, random);
      final double away = Math.hypot(spot.getX() - PLAYER.getX(), spot.getZ() - PLAYER.getZ());
      assertTrue(away > BountyGround.NEAREST - 1.0 && away < BountyGround.FURTHEST + 1.0);
    }
  }
}
