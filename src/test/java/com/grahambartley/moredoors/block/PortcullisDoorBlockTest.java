package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.registry.DoorSettings;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PortcullisDoorBlockTest {

  private static final PortcullisDoorBlock PORTCULLIS =
      new PortcullisDoorBlock(BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY).get());

  @Test
  @DisplayName("a portcullis leaves the whole panel showing as it rises, with no housing over it")
  void aPortcullisHasNoHousing() {
    assertFalse(PORTCULLIS.hasFixedHead());
  }

  @Test
  @DisplayName("a portcullis is solid to anything that is not an arrow or other projectile")
  void aPortcullisStopsWhatIsNotAProjectile() {
    assertFalse(PortcullisDoorBlock.passesThrough(ShapeContext.absent()));
  }
}
