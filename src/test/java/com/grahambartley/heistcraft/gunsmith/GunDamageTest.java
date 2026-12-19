package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.shared.guns.item.GunItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunDamageTest {

  private static final GunConfig DOUBLED = GunConfig.DEFAULT.withGunDamage(200);

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  private static ItemStack otherModsGun() {
    return new ItemStack(
        new GunItem(Identifier.of("othermod", "musket"), new Item.Settings().maxDamage(100)));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every HeistCraft gun is scaled by gun damage")
  void oursAreScaled(final Firearm gun) {
    final ItemStack stack = new ItemStack(Gunsmithing.gun(gun));
    assertTrue(GunDamage.ours(stack));
    assertEquals(12.0, GunDamage.scaled(stack, 6.0, DOUBLED), 1.0E-9);
  }

  @Test
  @DisplayName("another mod's gun keeps its own damage")
  void othersAreKept() {
    assertFalse(GunDamage.ours(otherModsGun()));
    assertEquals(6.0, GunDamage.scaled(otherModsGun(), 6.0, DOUBLED), 1.0E-9);
  }

  @Test
  @DisplayName("an item that is not a gun is never scaled")
  void notAGun() {
    final ItemStack stick = new ItemStack(new Item(new Item.Settings()));
    assertFalse(GunDamage.ours(stick));
    assertFalse(GunDamage.ours(ItemStack.EMPTY));
    assertEquals(6.0, GunDamage.scaled(stick, 6.0, DOUBLED), 1.0E-9);
  }

  @Test
  @DisplayName("at the default, a HeistCraft gun deals exactly its blow")
  void defaultKeepsTheBlow() {
    assertEquals(
        6.0,
        GunDamage.scaled(
            new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)), 6.0, GunConfig.DEFAULT),
        1.0E-9);
  }
}
