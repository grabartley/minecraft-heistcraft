package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.registry.DoorDefinition;
import com.grahambartley.moredoors.registry.DoorKind;
import com.grahambartley.moredoors.registry.DoorRegistrar;
import com.grahambartley.moredoors.registry.DoorRegistrations;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;

public final class TestDoors {

  private static final String HAND_OPENED = "spruce_test_door";
  private static final String REDSTONE_ONLY = "brass_test_door";
  private static final String SALOON = "swinging_test_door";
  private static final String SLIDING = "sliding_test_door";
  private static final String PORTCULLIS = "grille_test_door";
  private static final String ROLLER_SHUTTER = "shutter_test_door";

  private static final DoorRegistrations UNREGISTERED =
      new DoorRegistrations() {
        @Override
        public void registerBlock(final Identifier id, final DoorBlock block) {}

        @Override
        public void registerItem(final Identifier id, final BlockItem item) {}
      };

  private TestDoors() {}

  public static RegisteredDoor handOpened() {
    return built(definition(HAND_OPENED, BlockSetType.OAK, DoorKind.MULTI_BLOCK));
  }

  public static RegisteredDoor redstoneOnly() {
    return built(definition(REDSTONE_ONLY, BlockSetType.IRON, DoorKind.MULTI_BLOCK));
  }

  public static RegisteredDoor saloon() {
    return built(definition(SALOON, BlockSetType.OAK, DoorKind.SALOON));
  }

  public static RegisteredDoor sliding() {
    return built(definition(SLIDING, BlockSetType.OAK, DoorKind.SLIDING));
  }

  public static RegisteredDoor portcullis() {
    return built(definition(PORTCULLIS, BlockSetType.IRON, DoorKind.PORTCULLIS));
  }

  public static RegisteredDoor rollerShutter() {
    return built(
        definition(ROLLER_SHUTTER, ModBlockSetTypes.ROLLER_SHUTTER, DoorKind.ROLLER_SHUTTER));
  }

  public static RegisteredDoor ofKind(final DoorKind kind) {
    return built(
        definition(kind.name().toLowerCase(Locale.ROOT) + "_door", BlockSetType.OAK, kind));
  }

  public static List<RegisteredDoor> multiBlock() {
    return List.of(handOpened(), redstoneOnly());
  }

  private static DoorDefinition definition(
      final String name, final BlockSetType blockSetType, final DoorKind kind) {
    return DoorDefinition.of(
            name, blockSetType, DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH))
        .with(kind);
  }

  private static RegisteredDoor built(final DoorDefinition definition) {
    return new DoorRegistrar(UNREGISTERED).register(definition);
  }
}
