package com.grahambartley.heistcraft.registry;

import com.grahambartley.heistcraft.lock.BuiltInLockSlot;
import java.util.List;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;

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
                  "netherite_door",
                  ModBlockSetTypes.NETHERITE_DOOR,
                  DoorSettings.metal(MapColor.BLACK, BlockSoundGroup.NETHERITE))
              .with(BuiltInLockSlot.NETHERITE_DOOR),
          DoorDefinition.of(
              "deepslate_door",
              ModBlockSetTypes.DEEPSLATE_DOOR,
              DoorSettings.stone(MapColor.DEEPSLATE_GRAY, BlockSoundGroup.POLISHED_DEEPSLATE)),
          DoorDefinition.of(
              "quartz_door", ModBlockSetTypes.STONE_DOOR, DoorSettings.stone(MapColor.OFF_WHITE)),
          DoorDefinition.of(
              "barn_door",
              BlockSetType.OAK,
              DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH)),
          DoorDefinition.of(
                  "screen_door",
                  BlockSetType.OAK,
                  DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.LIGHT_WOOD_STRENGTH))
              .with(DoorTransparency.TRANSLUCENT),
          DoorDefinition.of(
              "barred_door", BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY)),
          DoorDefinition.of(
              "tuff_brick_door",
              ModBlockSetTypes.TUFF_BRICK_DOOR,
              DoorSettings.stone(MapColor.TERRACOTTA_GRAY, BlockSoundGroup.TUFF_BRICKS)),
          DoorDefinition.of(
              "sandstone_door",
              ModBlockSetTypes.STONE_DOOR,
              DoorSettings.stone(MapColor.PALE_YELLOW)),
          DoorDefinition.of(
              "prismarine_door", ModBlockSetTypes.STONE_DOOR, DoorSettings.stone(MapColor.CYAN)),
          DoorDefinition.of(
              "purpur_door", ModBlockSetTypes.STONE_DOOR, DoorSettings.stone(MapColor.MAGENTA)),
          DoorDefinition.of(
              "gilded_blackstone_door",
              ModBlockSetTypes.GILDED_BLACKSTONE_DOOR,
              DoorSettings.stone(MapColor.BLACK, BlockSoundGroup.GILDED_BLACKSTONE)),
          DoorDefinition.of(
              "keep_door",
              BlockSetType.DARK_OAK,
              DoorSettings.wood(MapColor.BROWN, DoorSettings.WOOD_STRENGTH)),
          DoorDefinition.of(
              "porthole_door",
              BlockSetType.SPRUCE,
              DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH)),
          DoorDefinition.of(
              "mushroom_door",
              ModBlockSetTypes.MUSHROOM_DOOR,
              DoorSettings.wood(MapColor.RED, DoorSettings.LIGHT_WOOD_STRENGTH)),
          DoorDefinition.of(
              "bone_door",
              ModBlockSetTypes.BONE_DOOR,
              DoorSettings.stone(MapColor.PALE_YELLOW, BlockSoundGroup.BONE)),
          DoorDefinition.of(
              "wrought_iron_door", BlockSetType.IRON, DoorSettings.metal(MapColor.BLACK)),
          DoorDefinition.of(
                  "ice_door", ModBlockSetTypes.GLASS_DOOR, DoorSettings.glass(MapColor.PALE_PURPLE))
              .with(DoorTransparency.TRANSLUCENT),
          DoorDefinition.of(
              "amethyst_door",
              ModBlockSetTypes.AMETHYST_DOOR,
              DoorSettings.stone(MapColor.PURPLE, BlockSoundGroup.AMETHYST_BLOCK)),
          DoorDefinition.of(
              "sculk_door",
              ModBlockSetTypes.SCULK_DOOR,
              DoorSettings.stone(MapColor.BLACK, BlockSoundGroup.SCULK)),
          DoorDefinition.of(
                  "bookshelf_door",
                  BlockSetType.OAK,
                  DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.LIGHT_WOOD_STRENGTH))
              .with(DoorKind.BOOKSHELF),
          DoorDefinition.of(
                  "stained_glass_door",
                  ModBlockSetTypes.GLASS_DOOR,
                  DoorSettings.glass(MapColor.CLEAR))
              .with(DoorTransparency.TRANSLUCENT)
              .with(DoorKind.DYED),
          DoorDefinition.of(
                  "dutch_door",
                  BlockSetType.OAK,
                  DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH))
              .with(DoorKind.DUTCH),
          DoorDefinition.of(
                  "pet_door",
                  BlockSetType.OAK,
                  DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH))
              .with(DoorKind.PET),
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
              .with(DoorKind.ROLLER_SHUTTER),
          DoorDefinition.of(
                  "curtain_door", ModBlockSetTypes.CURTAIN_DOOR, DoorSettings.wool(MapColor.WHITE))
              .with(DoorKind.CURTAIN),
          DoorDefinition.of(
                  "automatic_door",
                  ModBlockSetTypes.AUTOMATIC_DOOR,
                  DoorSettings.glass(MapColor.TERRACOTTA_ORANGE))
              .with(DoorTransparency.TRANSLUCENT)
              .with(DoorKind.AUTOMATIC),
          DoorDefinition.of(
                  "vault_door",
                  ModBlockSetTypes.VAULT_DOOR,
                  DoorSettings.metal(MapColor.IRON_GRAY, BlockSoundGroup.VAULT))
              .with(DoorKind.VAULT)
              .with(BuiltInLockSlot.VAULT_DOOR),
          DoorDefinition.of(
                  "drawbridge_door",
                  ModBlockSetTypes.DRAWBRIDGE,
                  DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH))
              .with(DoorKind.DRAWBRIDGE),
          DoorDefinition.of(
                  "camouflage_door", ModBlockSetTypes.STONE_DOOR, DoorSettings.opaqueStone())
              .with(DoorKind.CAMOUFLAGE));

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
