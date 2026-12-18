package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class TabSlotTest {

  @Test
  @DisplayName("a slot is live only while its tab is showing")
  void enabledOnItsTab() {
    final AtomicReference<GunsmithTab> showing = new AtomicReference<>(GunsmithTab.ASSEMBLE);
    final TabSlot slot =
        new TabSlot(
            new SimpleInventory(1),
            0,
            new GunsmithLayout.Point(3, 4),
            GunsmithTab.LOAD,
            showing::get,
            stack -> true);
    assertFalse(slot.isEnabled());
    showing.set(GunsmithTab.LOAD);
    assertTrue(slot.isEnabled());
    assertEquals(GunsmithTab.LOAD, slot.tab());
    assertEquals(3, slot.x);
    assertEquals(4, slot.y);
  }

  @Test
  @DisplayName("it takes only what its rule accepts")
  void accepts() {
    final TabSlot slot =
        new TabSlot(
            new SimpleInventory(1),
            0,
            new GunsmithLayout.Point(0, 0),
            GunsmithTab.LOAD,
            () -> GunsmithTab.LOAD,
            stack -> stack.isOf(Items.PAPER));
    assertTrue(slot.canInsert(new ItemStack(Items.PAPER)));
    assertFalse(slot.canInsert(new ItemStack(Items.STICK)));
  }
}
