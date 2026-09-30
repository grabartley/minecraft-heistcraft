package com.grahambartley.moredoors.registry;

import java.util.List;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;

public final class ModDoors {

  public static final List<DoorDefinition> DEFINITIONS =
      List.of(
          DoorDefinition.of(
                  "glass_door", ModBlockSetTypes.GLASS_DOOR, DoorSettings.glass(MapColor.OAK_TAN))
              .with(DoorTransparency.TRANSLUCENT),
          DoorDefinition.of(
                  "windowed_door",
                  BlockSetType.OAK,
                  DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH))
              .with(DoorTransparency.TRANSLUCENT),
          DoorDefinition.of("gold_door", BlockSetType.IRON, DoorSettings.metal(MapColor.GOLD)),
          DoorDefinition.of(
              "netherite_door", BlockSetType.IRON, DoorSettings.metal(MapColor.BLACK)),
          DoorDefinition.of(
              "deepslate_door", BlockSetType.STONE, DoorSettings.stone(MapColor.DEEPSLATE_GRAY)),
          DoorDefinition.of(
              "quartz_door", BlockSetType.STONE, DoorSettings.stone(MapColor.OFF_WHITE)),
          DoorDefinition.of(
              "barn_door",
              BlockSetType.OAK,
              DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH)),
          DoorDefinition.of(
              "screen_door",
              BlockSetType.OAK,
              DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.LIGHT_WOOD_STRENGTH)),
          DoorDefinition.of(
              "barred_door", BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY)),
          DoorDefinition.of(
                  "saloon_door",
                  BlockSetType.OAK,
                  DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.LIGHT_WOOD_STRENGTH))
              .with(DoorKind.SALOON),
          DoorDefinition.of(
                  "shoji_door",
                  BlockSetType.CHERRY,
                  DoorSettings.cherry(MapColor.TERRACOTTA_WHITE, DoorSettings.LIGHT_WOOD_STRENGTH))
              .with(DoorKind.SLIDING),
          DoorDefinition.of(
                  "portcullis_door", BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY))
              .with(DoorKind.PORTCULLIS),
          DoorDefinition.of(
                  "roller_shutter_door",
                  ModBlockSetTypes.ROLLER_SHUTTER,
                  DoorSettings.metal(MapColor.IRON_GRAY))
              .with(DoorKind.ROLLER_SHUTTER));

  private static List<RegisteredDoor> doors = List.of();

  private ModDoors() {}

  public static void register() {
    register(new MinecraftDoorRegistrations());
  }

  public static void register(final DoorRegistrations registrations) {
    doors = new DoorRegistrar(registrations).registerAll(DEFINITIONS);
  }

  public static List<RegisteredDoor> doors() {
    return doors;
  }
}
