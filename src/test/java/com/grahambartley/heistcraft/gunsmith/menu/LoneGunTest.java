package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LoneGunTest {

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  private static ItemStack revolver() {
    return new ItemStack(Gunsmithing.gun(Firearm.REVOLVER));
  }

  @Test
  @DisplayName("a gun is alone when every other slot is empty, wherever it sits")
  void alone() {
    final ItemStack gun = revolver();
    assertSame(gun, LoneGun.in(List.of(ItemStack.EMPTY, gun, ItemStack.EMPTY)).orElseThrow().gun());
  }

  @Test
  @DisplayName("an empty grid, a second item or something that is not a gun is no lone gun")
  void notAlone() {
    assertTrue(LoneGun.in(List.of(ItemStack.EMPTY)).isEmpty());
    assertTrue(LoneGun.in(List.of(revolver(), new ItemStack(Items.STICK))).isEmpty());
    assertTrue(LoneGun.in(List.of(revolver(), revolver())).isEmpty());
    assertTrue(LoneGun.in(List.of(new ItemStack(Items.STICK))).isEmpty());
  }

  @Test
  @DisplayName("a gun with nothing fitted lists nothing")
  void nothingFitted() {
    assertTrue(new LoneGun(revolver()).mods().isEmpty());
  }
}
