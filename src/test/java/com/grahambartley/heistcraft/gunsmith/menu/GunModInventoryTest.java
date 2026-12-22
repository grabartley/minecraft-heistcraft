package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunModInventoryTest {

  private static final int OPTIC = GunModSlots.ALL.indexOf(GunModSlots.OPTIC);

  static GunModInventory withoutAGun() {
    final PlayerEntity player = mock(PlayerEntity.class);
    final World world = mock(World.class);
    when(player.getWorld()).thenReturn(world);
    return new GunModInventory(player, new SimpleInventory(1));
  }

  @Test
  @DisplayName("one slot per mod slot the bench knows, each holding one item")
  void shape() {
    final GunModInventory mods = withoutAGun();
    assertEquals(GunModSlots.ALL.size(), mods.size());
    assertEquals(1, mods.getMaxCountPerStack());
    assertEquals(GunModSlots.OPTIC, GunModInventory.slotName(OPTIC));
  }

  @Test
  @DisplayName("with no gun, every slot is missing, empty, and refuses mods")
  void noGun() {
    final GunModInventory mods = withoutAGun();
    assertFalse(mods.has(OPTIC));
    assertFalse(mods.fits(OPTIC, new ItemStack(Items.SPYGLASS)));
    mods.setStack(OPTIC, new ItemStack(Items.SPYGLASS));
    assertTrue(mods.isEmpty());
    assertTrue(mods.getStack(OPTIC).isEmpty());
    assertTrue(mods.removeStack(OPTIC).isEmpty());
  }
}
