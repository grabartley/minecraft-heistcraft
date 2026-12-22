package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModSlotTest {

  private static ModSlot opticWithoutAGun() {
    return new ModSlot(
        GunModInventoryTest.withoutAGun(),
        GunModSlots.ALL.indexOf(GunModSlots.OPTIC),
        GunsmithLayout.MOD_SLOTS.get(GunModSlots.OPTIC),
        () -> GunsmithTab.MODIFY);
  }

  @Test
  @DisplayName("it sits where the layout puts its mod slot and lives on the Modify tab")
  void placement() {
    final ModSlot optic = opticWithoutAGun();
    assertEquals(GunModSlots.OPTIC, optic.slotName());
    assertEquals(GunsmithLayout.MOD_SLOTS.get(GunModSlots.OPTIC).x(), optic.x);
    assertEquals(GunsmithTab.MODIFY, optic.tab());
    assertEquals(1, optic.getMaxItemCount());
  }

  @Test
  @DisplayName("with no gun it is unavailable, takes nothing and gives nothing")
  void noGun() {
    final ModSlot optic = opticWithoutAGun();
    assertFalse(optic.available());
    assertFalse(optic.canInsert(new ItemStack(Items.SPYGLASS)));
    assertFalse(optic.canTakeItems(null));
    assertTrue(optic.getStack().isEmpty());
  }
}
