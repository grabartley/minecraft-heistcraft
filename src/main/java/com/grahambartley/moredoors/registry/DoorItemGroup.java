package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.item.BaseDoorItem;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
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

  public static void register(final Supplier<List<RegisteredDoor>> doors) {
    Registry.register(
        Registries.ITEM_GROUP,
        ID,
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(icon(doors.get())))
            .displayName(Text.translatable(TRANSLATION_KEY))
            .entries((displayContext, entries) -> entries(doors.get()).forEach(entries::add))
            .build());
  }

  public static List<BaseDoorItem> entries(final List<RegisteredDoor> doors) {
    return doors.stream().map(RegisteredDoor::item).toList();
  }

  public static Optional<BaseDoorItem> firstDoorItem(final List<RegisteredDoor> doors) {
    return doors.stream().findFirst().map(RegisteredDoor::item);
  }

  private static Item icon(final List<RegisteredDoor> doors) {
    return firstDoorItem(doors).map(Item.class::cast).orElse(Items.OAK_DOOR);
  }
}
