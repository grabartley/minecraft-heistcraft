package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import com.grahambartley.moredoors.registry.DoorDefinition;
import com.grahambartley.moredoors.registry.DoorKind;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.item.Item;
import net.minecraft.item.TallBlockItem;

public final class TestDoors {

  public static final String HAND_OPENED = "spruce_test_door";
  public static final String REDSTONE_ONLY = "brass_test_door";
  public static final String SALOON = "swinging_test_door";

  private TestDoors() {}

  public static RegisteredDoor handOpened() {
    return door(HAND_OPENED, BlockSetType.OAK);
  }

  public static RegisteredDoor redstoneOnly() {
    return door(REDSTONE_ONLY, BlockSetType.IRON);
  }

  public static RegisteredDoor saloon() {
    final DoorDefinition definition =
        DoorDefinition.of(
                SALOON,
                BlockSetType.OAK,
                DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH))
            .with(DoorKind.SALOON);
    final SaloonDoorBlock block =
        new SaloonDoorBlock(definition.blockSetType(), definition.blockSettings().get());
    return new RegisteredDoor(definition, block, new TallBlockItem(block, new Item.Settings()));
  }

  public static List<RegisteredDoor> both() {
    return List.of(handOpened(), redstoneOnly());
  }

  private static RegisteredDoor door(final String name, final BlockSetType blockSetType) {
    final DoorDefinition definition =
        DoorDefinition.of(
            name, blockSetType, DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH));
    final BaseDoorBlock block = new BaseDoorBlock(blockSetType, definition.blockSettings().get());
    return new RegisteredDoor(definition, block, new BaseDoorItem(block, new Item.Settings()));
  }
}
