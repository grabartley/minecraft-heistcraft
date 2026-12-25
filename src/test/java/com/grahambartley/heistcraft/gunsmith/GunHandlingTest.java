package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.shared.guns.api.GunItem;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.Map;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunHandlingTest {

  private static final Map<GunStat, Double> USUAL =
      Map.of(
          GunStat.RELOAD_TICKS, 40.0,
          GunStat.EMPTY_RELOAD_TICKS, 50.0,
          GunStat.SPEEDLOADER_RELOAD_TICKS, 0.0,
          GunStat.RECOIL, 2.0,
          GunStat.AIM_TICKS, 6.0,
          GunStat.SPRINT_TO_FIRE_TICKS, 8.0);

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  private static ItemStack pistol() {
    return new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL));
  }

  private static GunStats usual() {
    return new GunStats(USUAL);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 1", "1, 0.9", "2, 0.8", "3, 0.7"})
  @DisplayName("Fast Hands shortens every reload and the kick, and leaves aiming alone")
  void fastHands(final int rank, final double left) {
    final GunStats handled =
        GunHandling.inTheHandsOf(
            SkilledPlayers.knowing("loud/fast_hands", rank), pistol(), usual());
    assertEquals(40.0 * left, handled.get(GunStat.RELOAD_TICKS), 1e-9);
    assertEquals(50.0 * left, handled.get(GunStat.EMPTY_RELOAD_TICKS), 1e-9);
    assertEquals(0.0, handled.get(GunStat.SPEEDLOADER_RELOAD_TICKS), 1e-9);
    assertEquals(2.0 * left, handled.get(GunStat.RECOIL), 1e-9);
    assertEquals(6.0, handled.get(GunStat.AIM_TICKS), 1e-9);
    assertEquals(8.0, handled.get(GunStat.SPRINT_TO_FIRE_TICKS), 1e-9);
  }

  @Test
  @DisplayName("a player rushing a doorway aims and leaves a sprint in half the time")
  void rushed() {
    final GunStats handled =
        GunHandling.inTheHandsOf(
            SkilledPlayers.marked(SkilledPlayers.knowing("loud/first_through_the_door", 1), true),
            pistol(),
            usual());
    assertEquals(3.0, handled.get(GunStat.AIM_TICKS), 1e-9);
    assertEquals(4.0, handled.get(GunStat.SPRINT_TO_FIRE_TICKS), 1e-9);
    assertEquals(40.0, handled.get(GunStat.RELOAD_TICKS), 1e-9);
  }

  @Test
  @DisplayName("once the rush is over, aiming takes its usual time")
  void rushOver() {
    final GunStats handled =
        GunHandling.inTheHandsOf(
            SkilledPlayers.knowing("loud/first_through_the_door", 1), pistol(), usual());
    assertEquals(6.0, handled.get(GunStat.AIM_TICKS), 1e-9);
    assertEquals(8.0, handled.get(GunStat.SPRINT_TO_FIRE_TICKS), 1e-9);
  }

  @Test
  @DisplayName("a gun its mods have already eased never loses more than 80% in all")
  void modded() {
    final GunStats eased =
        usual()
            .with(GunStat.RELOAD_TICKS, 10.0)
            .with(GunStat.RECOIL, 0.5)
            .with(GunStat.AIM_TICKS, 2.0);
    final GunStats handled = GunHandling.handled(usual(), eased, 0.7, 0.7, 0.5);
    assertEquals(8.0, handled.get(GunStat.RELOAD_TICKS), 1e-9);
    assertEquals(0.4, handled.get(GunStat.RECOIL), 1e-9);
    assertEquals(1.2, handled.get(GunStat.AIM_TICKS), 1e-9);
    assertEquals(4.0, handled.get(GunStat.SPRINT_TO_FIRE_TICKS), 1e-9);
  }

  @Test
  @DisplayName("another mod's gun, and a guard's, handle as they always do")
  void notOurs() {
    final GunStats stats = usual();
    final ItemStack musket =
        new ItemStack(
            new GunItem(Identifier.of("othermod", "carbine"), new Item.Settings().maxDamage(100)));
    assertSame(
        stats,
        GunHandling.inTheHandsOf(SkilledPlayers.knowing("loud/fast_hands", 3), musket, stats));
    assertSame(stats, GunHandling.inTheHandsOf(mock(HuskEntity.class), pistol(), stats));
  }
}
