package com.grahambartley.heistcraft.registry;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import net.minecraft.block.BlockSetType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public final class ModBlockSetTypes {

  public static final BlockSetType GLASS_DOOR =
      door(
          "glass_door",
          BlockSetType.OAK,
          BlockSoundGroup.GLASS,
          DoorSoundEvents.GLASS_DOOR_CLOSE,
          DoorSoundEvents.GLASS_DOOR_OPEN);

  public static final BlockSetType STONE_DOOR =
      door(
          "stone_door",
          BlockSetType.STONE,
          BlockSoundGroup.STONE,
          DoorSoundEvents.STONE_DOOR_CLOSE,
          DoorSoundEvents.STONE_DOOR_OPEN);

  public static final BlockSetType DEEPSLATE_DOOR =
      door(
          "deepslate_door",
          BlockSetType.STONE,
          BlockSoundGroup.POLISHED_DEEPSLATE,
          DoorSoundEvents.STONE_DOOR_CLOSE,
          DoorSoundEvents.STONE_DOOR_OPEN);

  public static final BlockSetType NETHERITE_DOOR =
      door(
          "netherite_door",
          BlockSetType.IRON,
          BlockSoundGroup.NETHERITE,
          BlockSetType.IRON.doorClose(),
          BlockSetType.IRON.doorOpen());

  public static final BlockSetType ROLLER_SHUTTER =
      BlockSetType.register(
          new BlockSetType(
              HeistCraft.MOD_ID + ":roller_shutter",
              true,
              false,
              false,
              BlockSetType.ActivationRule.MOBS,
              BlockSoundGroup.METAL,
              SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE,
              SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
              SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE,
              SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
              SoundEvents.BLOCK_METAL_PRESSURE_PLATE_CLICK_OFF,
              SoundEvents.BLOCK_METAL_PRESSURE_PLATE_CLICK_ON,
              SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF,
              SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON));

  public static final BlockSetType DOORBELL =
      BlockSetType.register(
          new BlockSetType(
              HeistCraft.MOD_ID + ":doorbell",
              false,
              false,
              false,
              BlockSetType.ActivationRule.MOBS,
              BlockSoundGroup.COPPER,
              SoundEvents.BLOCK_COPPER_DOOR_CLOSE,
              SoundEvents.BLOCK_COPPER_DOOR_OPEN,
              SoundEvents.BLOCK_COPPER_TRAPDOOR_CLOSE,
              SoundEvents.BLOCK_COPPER_TRAPDOOR_OPEN,
              SoundEvents.BLOCK_METAL_PRESSURE_PLATE_CLICK_OFF,
              SoundEvents.BLOCK_METAL_PRESSURE_PLATE_CLICK_ON,
              SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF,
              SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON));

  public static final BlockSetType TUFF_BRICK_DOOR =
      door(
          "tuff_brick_door",
          BlockSetType.STONE,
          BlockSoundGroup.TUFF_BRICKS,
          SoundEvents.BLOCK_COPPER_DOOR_CLOSE,
          SoundEvents.BLOCK_COPPER_DOOR_OPEN);

  public static final BlockSetType GILDED_BLACKSTONE_DOOR =
      door(
          "gilded_blackstone_door",
          BlockSetType.STONE,
          BlockSoundGroup.GILDED_BLACKSTONE,
          DoorSoundEvents.STONE_DOOR_CLOSE,
          DoorSoundEvents.STONE_DOOR_OPEN);

  public static final BlockSetType BONE_DOOR =
      door(
          "bone_door",
          BlockSetType.STONE,
          BlockSoundGroup.BONE,
          SoundEvents.BLOCK_BAMBOO_WOOD_DOOR_CLOSE,
          SoundEvents.BLOCK_BAMBOO_WOOD_DOOR_OPEN);

  public static final BlockSetType MUSHROOM_DOOR =
      door(
          "mushroom_door",
          BlockSetType.CRIMSON,
          BlockSoundGroup.WOOD,
          BlockSetType.CRIMSON.doorClose(),
          BlockSetType.CRIMSON.doorOpen());

  public static final BlockSetType AMETHYST_DOOR =
      door(
          "amethyst_door",
          BlockSetType.STONE,
          BlockSoundGroup.AMETHYST_BLOCK,
          SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE,
          SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE);

  public static final BlockSetType SCULK_DOOR =
      door(
          "sculk_door",
          BlockSetType.STONE,
          BlockSoundGroup.SCULK,
          SoundEvents.INTENTIONALLY_EMPTY,
          SoundEvents.INTENTIONALLY_EMPTY);

  public static final BlockSetType CURTAIN_DOOR =
      door(
          "curtain_door",
          BlockSetType.OAK,
          BlockSoundGroup.WOOL,
          SoundEvents.ITEM_BUNDLE_INSERT,
          SoundEvents.ITEM_BUNDLE_REMOVE_ONE);

  public static final BlockSetType AUTOMATIC_DOOR =
      door(
          "automatic_door",
          BlockSetType.IRON,
          BlockSoundGroup.GLASS,
          SoundEvents.BLOCK_VAULT_CLOSE_SHUTTER,
          SoundEvents.BLOCK_VAULT_OPEN_SHUTTER);

  public static final BlockSetType VAULT_DOOR =
      BlockSetType.register(
          new BlockSetType(
              HeistCraft.MOD_ID + ":vault_door",
              true,
              false,
              false,
              BlockSetType.ActivationRule.MOBS,
              BlockSoundGroup.VAULT,
              SoundEvents.BLOCK_VAULT_DEACTIVATE,
              SoundEvents.BLOCK_VAULT_ACTIVATE,
              SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE,
              SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
              SoundEvents.BLOCK_METAL_PRESSURE_PLATE_CLICK_OFF,
              SoundEvents.BLOCK_METAL_PRESSURE_PLATE_CLICK_ON,
              SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF,
              SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON));

  public static final BlockSetType DRAWBRIDGE =
      BlockSetType.register(
          new BlockSetType(
              HeistCraft.MOD_ID + ":drawbridge",
              true,
              false,
              false,
              BlockSetType.ActivationRule.EVERYTHING,
              BlockSoundGroup.WOOD,
              SoundEvents.BLOCK_CHAIN_PLACE,
              SoundEvents.BLOCK_CHAIN_BREAK,
              SoundEvents.BLOCK_WOODEN_TRAPDOOR_CLOSE,
              SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN,
              SoundEvents.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_OFF,
              SoundEvents.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_ON,
              SoundEvents.BLOCK_WOODEN_BUTTON_CLICK_OFF,
              SoundEvents.BLOCK_WOODEN_BUTTON_CLICK_ON));

  private ModBlockSetTypes() {}

  private static BlockSetType door(
      final String name,
      final BlockSetType behaviour,
      final BlockSoundGroup sounds,
      final SoundEvent close,
      final SoundEvent open) {
    return BlockSetType.register(
        new BlockSetType(
            HeistCraft.MOD_ID + ":" + name,
            behaviour.canOpenByHand(),
            behaviour.canOpenByWindCharge(),
            behaviour.canButtonBeActivatedByArrows(),
            behaviour.pressurePlateSensitivity(),
            sounds,
            close,
            open,
            behaviour.trapdoorClose(),
            behaviour.trapdoorOpen(),
            behaviour.pressurePlateClickOff(),
            behaviour.pressurePlateClickOn(),
            behaviour.buttonClickOff(),
            behaviour.buttonClickOn()));
  }
}
