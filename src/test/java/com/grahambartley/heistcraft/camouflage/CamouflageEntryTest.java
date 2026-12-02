package com.grahambartley.heistcraft.camouflage;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class CamouflageEntryTest {

  @Test
  @DisplayName("an entry with no cells says the door has gone")
  void noCellsIsARemoval() {
    assertTrue(CamouflageEntry.removed(BlockPos.ORIGIN).isRemoval());
  }
}
