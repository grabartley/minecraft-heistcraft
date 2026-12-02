package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.registry.ModBlockSetTypes;
import net.minecraft.block.MapColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class CurtainDoorBlockTest {

  private final CurtainDoorBlock curtain =
      new CurtainDoorBlock(ModBlockSetTypes.CURTAIN_DOOR, DoorSettings.wool(MapColor.WHITE).get());

  @Test
  @DisplayName("a curtain hangs from a rod one pixel deep that stays put as it parts")
  void aCurtainHangsFromARod() {
    assertEquals(1.0 / 16.0, curtain.headDepth());
  }

  @Test
  @DisplayName("a curtain is a parting door, so it divides at its centre line at every width")
  void aCurtainParts() {
    assertTrue(curtain instanceof PartingDoorBlock);
  }
}
