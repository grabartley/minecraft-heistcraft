package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.registry.ModBlockSetTypes;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.PanelSoundSet;
import com.grahambartley.heistcraft.structure.SlidingPanel;
import java.util.Optional;
import net.minecraft.block.MapColor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class RollerShutterDoorBlockTest {

  @BeforeAll
  static void registerSounds() {
    ModSounds.register();
  }

  private static final RollerShutterDoorBlock SHUTTER =
      new RollerShutterDoorBlock(
          ModBlockSetTypes.ROLLER_SHUTTER, DoorSettings.metal(MapColor.IRON_GRAY).get());

  @Test
  @DisplayName("a roller shutter keeps its housing in place while the slats roll up under it")
  void aShutterKeepsItsHousing() {
    assertEquals(SlidingPanel.EDGE_LEFT_SHOWING, SHUTTER.headDepth());
  }

  @Test
  @DisplayName("a roller shutter is a rising door")
  void aShutterRises() {
    assertTrue(SHUTTER instanceof RisingDoorBlock);
  }

  @Test
  @DisplayName("it plays its own sounds as it moves, lands, and stows")
  void itPlaysItsOwnSounds() {
    assertEquals(
        Optional.of(
            new PanelSoundSet(
                ModSounds.shutterRattle(),
                RollerShutterDoorBlock.RATTLE_EVERY_TICKS,
                ModSounds.shutterShut(),
                ModSounds.shutterStow())),
        SHUTTER.panelSounds());
  }

  @Test
  @DisplayName("it sounds its own movement, so the plain door sound never plays over it")
  void itSoundsItsOwnMovement() {
    assertTrue(SHUTTER.soundsItsOwnMovement());
  }
}
