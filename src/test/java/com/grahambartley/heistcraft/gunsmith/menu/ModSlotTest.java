package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.shared.guns.data.GunData;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModSlotTest {

  private static GunData data;

  @BeforeAll
  static void register() {
    data = GunModInventoryTest.testData();
  }

  private static ModSlot slot(final String name, final SimpleInventory gun) {
    final GunModInventory mods = new GunModInventory(gun, () -> data);
    return new ModSlot(
        mods,
        GunModSlots.ALL.indexOf(name),
        GunsmithLayout.MOD_SLOTS.get(name),
        () -> GunsmithTab.MODIFY);
  }

  private static SimpleInventory holding() {
    final SimpleInventory gun = new SimpleInventory(1);
    gun.setStack(0, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    return gun;
  }

  @Test
  @DisplayName("it sits where the layout puts its mod slot and lives on the Modify tab")
  void placement() {
    final ModSlot optic = slot(GunModSlots.OPTIC, holding());
    assertEquals(GunModSlots.OPTIC, optic.slotName());
    assertEquals(GunsmithLayout.MOD_SLOTS.get(GunModSlots.OPTIC).x(), optic.x);
    assertEquals(GunsmithTab.MODIFY, optic.tab());
    assertEquals(1, optic.getMaxItemCount());
  }

  @Test
  @DisplayName("it is available only when the gun has that slot")
  void available() {
    assertTrue(slot(GunModSlots.OPTIC, holding()).available());
    assertFalse(slot(GunModSlots.STOCK, holding()).available());
    assertFalse(slot(GunModSlots.OPTIC, new SimpleInventory(1)).available());
  }

  @Test
  @DisplayName("it takes only a mod that fits, and can be emptied only when it holds one")
  void insertAndTake() {
    final SimpleInventory gun = holding();
    final ModSlot optic = slot(GunModSlots.OPTIC, gun);
    assertTrue(optic.canInsert(new ItemStack(Items.SPYGLASS)));
    assertFalse(optic.canInsert(new ItemStack(Items.IRON_BARS)));
    assertFalse(optic.canTakeItems(null));
    optic.setStack(new ItemStack(Items.SPYGLASS));
    assertTrue(optic.canTakeItems(null));
  }
}
