package com.grahambartley.heistcraft.vault.unique;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.kit.gear.ClothMaterials;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class UniqueItems {

  public static final int CAP_ARMOUR = 1;
  public static final int CAP_DURABILITY = 55;
  public static final int COAT_ARMOUR = 3;
  public static final int COAT_DURABILITY = 80;

  private static final Supplier<Ingredient> LEATHER = () -> Ingredient.ofItems(Items.LEATHER);

  private static Item tollKeepersCap;
  private static Item harbourMastersCoat;
  private static Item bankersWaistcoat;
  private static Item reserveMask;
  private static Item gildingKit;

  private UniqueItems() {}

  public static synchronized void register() {
    if (tollKeepersCap != null) {
      return;
    }
    tollKeepersCap = cap();
    harbourMastersCoat = coat("harbour_masters_coat");
    bankersWaistcoat = coat("bankers_waistcoat");
    reserveMask =
        worn(
            "reserve_mask",
            ClothMaterials.plain("reserve_mask", ArmorItem.Type.HELMET, HeistGear.MASK_ARMOUR),
            ArmorItem.Type.HELMET,
            HeistGear.MASK_DURABILITY);
    gildingKit = item("gilding_kit", new Item(unique().maxCount(1)));
  }

  private static Item cap() {
    return worn(
        "toll_keepers_cap",
        ClothMaterials.dyeable("toll_keepers_cap", ArmorItem.Type.HELMET, CAP_ARMOUR, LEATHER),
        ArmorItem.Type.HELMET,
        CAP_DURABILITY);
  }

  private static Item coat(final String name) {
    return worn(
        name,
        ClothMaterials.dyeable(name, ArmorItem.Type.CHESTPLATE, COAT_ARMOUR, LEATHER),
        ArmorItem.Type.CHESTPLATE,
        COAT_DURABILITY);
  }

  private static Item worn(
      final String name,
      final RegistryEntry<ArmorMaterial> material,
      final ArmorItem.Type slot,
      final int durability) {
    return item(name, new ArmorItem(material, slot, unique().maxDamage(durability)));
  }

  private static Item.Settings unique() {
    return new Item.Settings().rarity(Rarity.EPIC).fireproof();
  }

  private static Item item(final String name, final Item item) {
    return Registry.register(Registries.ITEM, Identifier.of(HeistCraft.MOD_ID, name), item);
  }

  public static List<Item> all() {
    return List.of(
        tollKeepersCap(), harbourMastersCoat(), bankersWaistcoat(), reserveMask(), gildingKit());
  }

  public static Item tollKeepersCap() {
    return require(tollKeepersCap);
  }

  public static Item harbourMastersCoat() {
    return require(harbourMastersCoat);
  }

  public static Item bankersWaistcoat() {
    return require(bankersWaistcoat);
  }

  public static Item reserveMask() {
    return require(reserveMask);
  }

  public static Item gildingKit() {
    return require(gildingKit);
  }

  private static Item require(final Item value) {
    if (value == null) {
      throw new IllegalStateException("The uniques are not registered yet");
    }
    return value;
  }
}
