package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import net.minecraft.block.MapColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class RollerShutterDoorBlockTest {

  private static final RollerShutterDoorBlock SHUTTER =
      new RollerShutterDoorBlock(
          ModBlockSetTypes.ROLLER_SHUTTER, DoorSettings.metal(MapColor.IRON_GRAY).get());

  @Test
  @DisplayName("a roller shutter keeps its housing in place while the slats roll up under it")
  void aShutterKeepsItsHousing() {
    assertTrue(SHUTTER.hasFixedHead());
  }

  @Test
  @DisplayName("a roller shutter is a rising door")
  void aShutterRises() {
    assertTrue(SHUTTER instanceof RisingDoorBlock);
  }
}
