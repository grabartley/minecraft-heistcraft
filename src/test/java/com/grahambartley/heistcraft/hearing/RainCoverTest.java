package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RainCoverTest {

  private static final BlockPos AT = new BlockPos(3, 70, -8);

  private static World world(
      final boolean raining, final boolean underTheSky, final Biome.Precipitation falls) {
    final Biome biome = mock(Biome.class);
    when(biome.getPrecipitation(AT)).thenReturn(falls);
    final World world = mock(World.class);
    when(world.isRaining()).thenReturn(raining);
    when(world.isSkyVisible(AT)).thenReturn(underTheSky);
    when(world.getBiome(any())).thenReturn(RegistryEntry.of(biome));
    return world;
  }

  private static LivingEntity shooterIn(final World world) {
    final LivingEntity shooter = mock(LivingEntity.class);
    when(shooter.getWorld()).thenReturn(world);
    when(shooter.getEyePos()).thenReturn(Vec3d.ofCenter(AT));
    return shooter;
  }

  @ParameterizedTest(name = "raining {0}, under the sky {1}, {2}: {3}")
  @CsvSource({
    "true, true, RAIN, 60",
    "false, true, RAIN, 80",
    "true, false, RAIN, 80",
    "true, true, SNOW, 80",
    "true, true, NONE, 80"
  })
  @DisplayName("a noise under falling rain carries 75% as far, and any other its full range")
  void heardAt(
      final boolean raining,
      final boolean underTheSky,
      final Biome.Precipitation falls,
      final double expected) {
    assertEquals(expected, RainCover.heardAt(world(raining, underTheSky, falls), AT, 80.0));
  }

  @Test
  @DisplayName("in clear weather a gun keeps the very stats it came with")
  void leavesStatsAloneInClearWeather() {
    final GunStats stats = GunStats.DEFAULTS.with(GunStat.HEARD_AT, 40.0);
    final LivingEntity shooter = shooterIn(world(false, true, Biome.Precipitation.RAIN));
    assertSame(stats, RainCover.over(shooter, ItemStack.EMPTY, stats));
  }

  @ParameterizedTest(name = "{0} blocks away, raining {1}: heard {2}")
  @CsvSource({
    "40, false, true",
    "41, false, false",
    "40, true, false",
    "31, true, false",
    "30, true, true"
  })
  @DisplayName("a gun heard at 40 is heard 40 blocks away in clear weather and not in rain")
  void aShotInTheRain(final double blocks, final boolean raining, final boolean heard) {
    final GunStats stats =
        RainCover.over(
            shooterIn(world(raining, true, Biome.Precipitation.RAIN)),
            ItemStack.EMPTY,
            GunStats.DEFAULTS.with(GunStat.HEARD_AT, 40.0));
    assertEquals(heard, Earshot.reaches(blocks * blocks, Earshot.of(stats)));
  }
}
