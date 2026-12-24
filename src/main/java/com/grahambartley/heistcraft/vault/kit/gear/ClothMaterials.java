package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class ClothMaterials {

  private static final int ENCHANTABILITY = 15;

  private ClothMaterials() {}

  public static RegistryEntry<ArmorMaterial> plain(
      final String name, final ArmorItem.Type slot, final int armour) {
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, name);
    return register(id, slot, armour, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(id)));
  }

  public static RegistryEntry<ArmorMaterial> dyeable(
      final String name,
      final ArmorItem.Type slot,
      final int armour,
      final Supplier<Ingredient> repair) {
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, name);
    return register(
        id,
        slot,
        armour,
        repair,
        List.of(
            new ArmorMaterial.Layer(id, "", true), new ArmorMaterial.Layer(id, "_overlay", false)));
  }

  private static RegistryEntry<ArmorMaterial> register(
      final Identifier id,
      final ArmorItem.Type slot,
      final int armour,
      final Supplier<Ingredient> repair,
      final List<ArmorMaterial.Layer> layers) {
    final Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
    for (final ArmorItem.Type type : ArmorItem.Type.values()) {
      defense.put(type, type == slot ? armour : 0);
    }
    return Registry.registerReference(
        Registries.ARMOR_MATERIAL,
        id,
        new ArmorMaterial(
            defense,
            ENCHANTABILITY,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            repair,
            layers,
            0.0f,
            0.0f));
  }
}
