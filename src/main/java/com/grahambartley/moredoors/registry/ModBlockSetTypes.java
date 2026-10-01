package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.block.BlockSetType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;

public final class ModBlockSetTypes {

  public static final BlockSetType GLASS_DOOR =
      BlockSetType.register(
          new BlockSetType(
              MoreDoors.MOD_ID + ":glass_door",
              BlockSetType.OAK.canOpenByHand(),
              BlockSetType.OAK.canOpenByWindCharge(),
              BlockSetType.OAK.canButtonBeActivatedByArrows(),
              BlockSetType.OAK.pressurePlateSensitivity(),
              BlockSoundGroup.GLASS,
              BlockSetType.OAK.doorClose(),
              BlockSetType.OAK.doorOpen(),
              BlockSetType.OAK.trapdoorClose(),
              BlockSetType.OAK.trapdoorOpen(),
              BlockSetType.OAK.pressurePlateClickOff(),
              BlockSetType.OAK.pressurePlateClickOn(),
              BlockSetType.OAK.buttonClickOff(),
              BlockSetType.OAK.buttonClickOn()));

  public static final BlockSetType ROLLER_SHUTTER =
      BlockSetType.register(
          new BlockSetType(
              MoreDoors.MOD_ID + ":roller_shutter",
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
              MoreDoors.MOD_ID + ":doorbell",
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

  private ModBlockSetTypes() {}
}
