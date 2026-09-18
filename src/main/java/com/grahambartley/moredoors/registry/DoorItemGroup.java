package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class DoorItemGroup {

  public static final Identifier ID = Identifier.of(MoreDoors.MOD_ID, "doors");
  public static final RegistryKey<ItemGroup> KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, ID);
  public static final String TRANSLATION_KEY = "itemGroup." + MoreDoors.MOD_ID + ".doors";

  private DoorItemGroup() {}

  public static void register(
      final Supplier<List<RegisteredDoor>> doors, final Supplier<List<Item>> extras) {
    Registry.register(
        Registries.ITEM_GROUP,
        ID,
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(icon(doors.get())))
            .displayName(Text.translatable(TRANSLATION_KEY))
            .entries(
                (displayContext, entries) ->
                    entries(doors.get(), extras.get()).forEach(entries::add))
            .build());
  }

  public static List<Item> entries(final List<RegisteredDoor> doors, final List<Item> extras) {
    final List<Item> items = new ArrayList<Item>(doors.stream().map(RegisteredDoor::item).toList());
    items.addAll(extras);
    return List.copyOf(items);
  }

  public static Optional<BlockItem> firstDoorItem(final List<RegisteredDoor> doors) {
    return doors.stream().findFirst().map(RegisteredDoor::item);
  }

  private static Item icon(final List<RegisteredDoor> doors) {
    return firstDoorItem(doors).map(Item.class::cast).orElse(Items.OAK_DOOR);
  }
}
