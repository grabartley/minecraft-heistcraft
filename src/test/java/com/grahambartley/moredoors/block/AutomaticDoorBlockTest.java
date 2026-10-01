package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AutomaticDoorBlockTest {

  private static final AutomaticDoorBlock DOOR =
      new AutomaticDoorBlock(
          ModBlockSetTypes.AUTOMATIC_DOOR, DoorSettings.glass(MapColor.TERRACOTTA_ORANGE).get());

  @Test
  @DisplayName("an automatic door keeps a header three pixels deep over its parting glass")
  void anAutomaticDoorHasAHeader() {
    assertEquals(3.0 / 16.0, DOOR.headDepth());
  }

  @Test
  @DisplayName("an automatic door answers a hand through its own interaction")
  void anAutomaticDoorUsesItsOwnInteraction() {
    assertSame(DoorInteractionPipeline.AUTOMATIC, DOOR.getInteractionPipeline());
  }

  @Test
  @DisplayName("no hand, villager, or zombie opens an automatic door the vanilla way")
  void nothingOpensItTheVanillaWay() {
    assertFalse(DoorBlock.canOpenByHand(DOOR.getDefaultState()));
  }
}
