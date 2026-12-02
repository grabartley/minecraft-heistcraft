package com.grahambartley.heistcraft.dye;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorPaintingTest {

  @Test
  @DisplayName("a cell with no colour recorded reads as undyed")
  void aCellWithNoColourReadsAsUndyed() {
    assertEquals(DoorDye.UNDYED, DoorPainting.dyeAt(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
  }
}
