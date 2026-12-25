package com.grahambartley.heistcraft.gunsmith;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunSettingsTest {

  private static final GunConfig OFF = with(GunConfig.GUNS_ENABLED, false).guns();

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @AfterEach
  void forgetTheClient() {
    GunSettings.useClientSettings(() -> GunConfig.DEFAULT);
  }

  private static Stream<Item> forGuns() {
    return Gunsmithing.all().stream().filter(item -> item != Gunsmithing.benchItem());
  }

  @ParameterizedTest
  @MethodSource("forGuns")
  @DisplayName("with guns off no gun, part, round, mod or gun oil can be made")
  void gunsOff(final Item item) {
    assertEquals(false, GunSettings.canBeMade(new ItemStack(item), OFF));
    assertTrue(GunSettings.canBeMade(new ItemStack(item), GunConfig.DEFAULT));
  }

  @Test
  @DisplayName("the bench and everything that is not for guns can be made either way")
  void othersKept() {
    assertTrue(GunSettings.canBeMade(new ItemStack(Gunsmithing.benchItem()), OFF));
    assertTrue(GunSettings.canBeMade(new ItemStack(Items.TORCH), OFF));
  }

  @ParameterizedTest(name = "jams {0}")
  @CsvSource({"true, 1", "false, 0"})
  @DisplayName("a gun wears and jams by the settings, whatever its own numbers are")
  void wearFollowsTheSettings(final boolean jams, final double failures) {
    final GunConfig guns =
        with(
                GunConfig.GUN_JAMS_ENABLED,
                jams,
                GunConfig.GUN_CLEAN_SHOTS,
                90,
                GunConfig.GUN_JAM_START,
                5)
            .guns();
    final GunStats worn =
        GunSettings.worn(
            new GunStats(
                Map.of(
                    GunStat.CLEAN_SHOTS, 10.0,
                    GunStat.FAILURE_START, 1.0,
                    GunStat.FAILURE_STEP, 1.0,
                    GunStat.FAILURE_MAX, 99.0,
                    GunStat.DAMAGE, 6.0)),
            guns);
    assertEquals(failures, worn.get(GunStat.FAILURES));
    assertEquals(90.0, worn.get(GunStat.CLEAN_SHOTS));
    assertEquals(5.0, worn.get(GunStat.FAILURE_START));
    assertEquals(1.0, worn.get(GunStat.FAILURE_STEP));
    assertEquals(15.0, worn.get(GunStat.FAILURE_MAX));
    assertEquals(6.0, worn.get(GunStat.DAMAGE));
  }

  @Test
  @DisplayName("a client world reads the settings its server sent")
  void clientSettings() {
    GunSettings.useClientSettings(() -> OFF);
    final World client = mock(World.class);
    when(client.isClient()).thenReturn(true);
    assertSame(OFF, GunSettings.in(client));
  }
}
