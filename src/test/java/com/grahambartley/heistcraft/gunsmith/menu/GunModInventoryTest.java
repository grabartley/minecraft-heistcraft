package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.shared.guns.data.GunData;
import com.grahambartley.shared.guns.data.GunSpec;
import com.grahambartley.shared.guns.data.ItemMatch;
import com.grahambartley.shared.guns.data.ModSpec;
import com.grahambartley.shared.guns.data.StatChanges;
import com.grahambartley.shared.guns.state.GunComponents;
import com.mojang.serialization.JsonOps;
import java.util.Map;
import java.util.Optional;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunModInventoryTest {

  private static final int OPTIC = GunModSlots.ALL.indexOf(GunModSlots.OPTIC);
  private static final int MUZZLE = GunModSlots.ALL.indexOf(GunModSlots.MUZZLE);
  private static final int STOCK = GunModSlots.ALL.indexOf(GunModSlots.STOCK);
  static GunData data;

  private SimpleInventory gunSlot;
  private GunModInventory mods;
  private int dirty;

  @BeforeAll
  static void register() {
    data = testData();
  }

  static GunData testData() {
    Gunsmithing.register();
    GunComponents.register();
    final GunSpec pistol =
        GunSpec.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"feed\":\"by_hand\",\"ammo\":\"minecraft:arrow\","
                        + "\"reload_steps\":[{\"name\":\"load\",\"action\":\"insert_round\"}],"
                        + "\"stats\":{\"true_range\":10,\"spent_range\":20},"
                        + "\"mod_slots\":{\"optic\":[\"minecraft:spyglass\"],\"muzzle\":[\"minecraft:iron_bars\"],\"finish\":[]}}"))
            .getOrThrow();
    return new GunData(
        Map.of(Gunsmithing.id(Firearm.SERVICE_PISTOL.id()), pistol),
        Map.of(),
        Map.of(
            Identifier.of("test", "scope"),
            mod("minecraft:spyglass", GunModSlots.OPTIC),
            Identifier.of("test", "brake"),
            mod("minecraft:iron_bars", GunModSlots.MUZZLE),
            Identifier.of("test", "butt"),
            mod("minecraft:bone", GunModSlots.STOCK)));
  }

  private static ModSpec mod(final String item, final String slot) {
    return new ModSpec(
        ItemMatch.item(Identifier.of(item)), slot, StatChanges.NONE, Optional.empty());
  }

  @BeforeEach
  void setUp() {
    dirty = 0;
    gunSlot =
        new SimpleInventory(1) {
          @Override
          public void markDirty() {
            dirty++;
          }
        };
    mods = new GunModInventory(gunSlot, () -> data);
  }

  private ItemStack holdPistol() {
    final ItemStack gun = new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL));
    gunSlot.setStack(0, gun);
    dirty = 0;
    return gun;
  }

  @Test
  @DisplayName("one slot per mod slot the bench knows, each holding one item")
  void shape() {
    assertEquals(GunModSlots.ALL.size(), mods.size());
    assertEquals(1, mods.getMaxCountPerStack());
    assertEquals(GunModSlots.OPTIC, GunModInventory.slotName(OPTIC));
  }

  @Test
  @DisplayName("with no gun, every slot is missing, empty, and refuses mods")
  void noGun() {
    assertTrue(mods.spec().isEmpty());
    assertFalse(mods.has(OPTIC));
    assertFalse(mods.fits(OPTIC, new ItemStack(Items.SPYGLASS)));
    assertTrue(mods.getStack(OPTIC).isEmpty());
    mods.setStack(OPTIC, new ItemStack(Items.SPYGLASS));
    assertTrue(mods.removeStack(OPTIC).isEmpty());
  }

  @Test
  @DisplayName("a gun shows only the slots its data file lists")
  void slotsFromData() {
    holdPistol();
    assertTrue(mods.has(OPTIC));
    assertTrue(mods.has(MUZZLE));
    assertTrue(mods.has(GunModSlots.ALL.indexOf(GunModSlots.FINISH)));
    assertFalse(mods.has(STOCK));
  }

  @Test
  @DisplayName("a mod fits only its own slot, and only if the gun lists it there")
  void fits() {
    holdPistol();
    assertTrue(mods.fits(OPTIC, new ItemStack(Items.SPYGLASS)));
    assertFalse(mods.fits(MUZZLE, new ItemStack(Items.SPYGLASS)));
    assertFalse(mods.fits(STOCK, new ItemStack(Items.BONE)));
    assertFalse(mods.fits(OPTIC, new ItemStack(Items.STICK)));
    assertEquals(Optional.of(OPTIC), mods.slotFor(new ItemStack(Items.SPYGLASS)));
    assertEquals(Optional.empty(), mods.slotFor(new ItemStack(Items.BONE)));
  }

  @Test
  @DisplayName("placing a mod fits one to the gun, and taking it gives it back as an item")
  void fitAndRemove() {
    final ItemStack gun = holdPistol();
    mods.setStack(OPTIC, new ItemStack(Items.SPYGLASS, 3));
    assertEquals(1, GunComponents.state(gun).mods().get(GunModSlots.OPTIC).getCount());
    assertEquals(Items.SPYGLASS, mods.getStack(OPTIC).getItem());
    assertFalse(mods.isEmpty());
    assertTrue(dirty > 0);
    final ItemStack taken = mods.removeStack(OPTIC, 1);
    assertEquals(Items.SPYGLASS, taken.getItem());
    assertTrue(GunComponents.state(gun).mods().isEmpty());
    assertTrue(mods.isEmpty());
  }

  @Test
  @DisplayName("a mod that does not fit is never fitted")
  void refusesMisfit() {
    final ItemStack gun = holdPistol();
    mods.setStack(STOCK, new ItemStack(Items.BONE));
    mods.setStack(OPTIC, new ItemStack(Items.IRON_BARS));
    assertTrue(GunComponents.state(gun).mods().isEmpty());
  }

  @Test
  @DisplayName("what the slot shows is a copy, so changing it cannot change the fitted mod")
  void getStackIsACopy() {
    final ItemStack gun = holdPistol();
    mods.setStack(OPTIC, new ItemStack(Items.SPYGLASS));
    mods.getStack(OPTIC).setCount(0);
    assertEquals(1, GunComponents.state(gun).mods().get(GunModSlots.OPTIC).getCount());
  }

  @Test
  @DisplayName("removing nothing, or zero items, leaves the mod in place")
  void removeZero() {
    final ItemStack gun = holdPistol();
    mods.setStack(OPTIC, new ItemStack(Items.SPYGLASS));
    assertTrue(mods.removeStack(OPTIC, 0).isEmpty());
    assertTrue(mods.removeStack(MUZZLE).isEmpty());
    assertEquals(1, GunComponents.state(gun).mods().size());
  }

  @Test
  @DisplayName("setting a slot empty takes the mod off, and clear takes every mod off")
  void clearing() {
    final ItemStack gun = holdPistol();
    mods.setStack(OPTIC, new ItemStack(Items.SPYGLASS));
    mods.setStack(MUZZLE, new ItemStack(Items.IRON_BARS));
    mods.setStack(OPTIC, ItemStack.EMPTY);
    assertEquals(1, GunComponents.state(gun).mods().size());
    mods.clear();
    assertTrue(GunComponents.state(gun).mods().isEmpty());
  }
}
