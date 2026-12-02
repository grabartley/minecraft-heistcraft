package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.registry.ModBlockSetTypes;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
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
    final AnimatedLeafDoorBlock plain =
        new AnimatedLeafDoorBlock(BlockSetType.OAK, DoorSettings.glass(MapColor.CLEAR).get());

    assertEquals(
        plain.getStateManager().getStates().size(), dyed.getStateManager().getStates().size());
  }
}
