package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.dye.DoorDye;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DyedDoorBlockTest {

  @Test
  @DisplayName("colour costs no block states, so a dyed door is as cheap as any other door")
  void colourCostsNoBlockStates() {
    final DyedDoorBlock dyed =
        new DyedDoorBlock(ModBlockSetTypes.GLASS_DOOR, DoorSettings.glass(MapColor.CLEAR).get());
    final BaseDoorBlock plain =
        new BaseDoorBlock(BlockSetType.OAK, DoorSettings.glass(MapColor.CLEAR).get());

    assertEquals(
        plain.getStateManager().getStates().size(), dyed.getStateManager().getStates().size());
  }

  @Test
  @DisplayName("a cell with no colour recorded reads as undyed")
  void aCellWithNoColourReadsAsUndyed() {
    assertEquals(DoorDye.UNDYED, DyedDoorBlock.dyeAt(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
  }
}
