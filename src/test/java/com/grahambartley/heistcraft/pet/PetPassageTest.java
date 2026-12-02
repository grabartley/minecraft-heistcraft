package com.grahambartley.heistcraft.pet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.PetDoorBlock;
import com.grahambartley.heistcraft.block.PetFlap;
import com.grahambartley.heistcraft.registry.DoorSettings;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PetPassageTest {

  private static final PetDoorBlock DOOR =
      new PetDoorBlock(
          BlockSetType.OAK, DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH).get());

  @Test
  @DisplayName("a pet no wider and no taller than a block fits the flap")
  void aPetUpToOneBlockFits() {
    assertTrue(PetPassage.fits(0.6f, 0.85f));
    assertTrue(PetPassage.fits(1.0f, 1.0f));
  }

  @Test
  @DisplayName("anything wider or taller than a block does not fit")
  void anythingBiggerDoesNotFit() {
    assertFalse(PetPassage.fits(1.3f, 0.9f));
    assertFalse(PetPassage.fits(0.6f, 1.8f));
  }

  @Test
  @DisplayName("only the flap cell of a closed pet door lets anything through")
  void onlyAShutFlapCellPasses() {
    assertTrue(
        PetPassage.isShutDoorFlap(DOOR.getDefaultState().with(PetDoorBlock.FLAP, PetFlap.SHUT)));
    assertTrue(
        PetPassage.isShutDoorFlap(DOOR.getDefaultState().with(PetDoorBlock.FLAP, PetFlap.FORWARD)));
    assertFalse(PetPassage.isShutDoorFlap(DOOR.getDefaultState()));
    assertFalse(
        PetPassage.isShutDoorFlap(
            DOOR.getDefaultState()
                .with(PetDoorBlock.FLAP, PetFlap.SHUT)
                .with(DoorBlock.OPEN, true)));
  }
}
