package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.PanelSoundSet;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PortcullisDoorBlockTest {

  @BeforeAll
  static void registerSounds() {
    ModSounds.register();
  }

  private static final PortcullisDoorBlock PORTCULLIS =
      new PortcullisDoorBlock(BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY).get());

  @Test
  @DisplayName("a portcullis leaves the whole panel showing as it rises, with no housing over it")
  void aPortcullisHasNoHousing() {
    assertEquals(0.0, PORTCULLIS.headDepth());
  }

  @Test
  @DisplayName("a portcullis is solid to anything that is not an arrow or other projectile")
  void aPortcullisStopsWhatIsNotAProjectile() {
    assertFalse(PortcullisDoorBlock.passesThrough(ShapeContext.absent()));
  }

  @Test
  @DisplayName("it plays its own sounds as it moves, lands, and stows")
  void itPlaysItsOwnSounds() {
    assertEquals(
        Optional.of(
            new PanelSoundSet(
                ModSounds.portcullisChain(),
                PortcullisDoorBlock.CHAIN_EVERY_TICKS,
                ModSounds.portcullisSlam(),
                ModSounds.portcullisCatch())),
        PORTCULLIS.panelSounds());
  }

  @Test
  @DisplayName("it sounds its own movement, so the plain door sound never plays over it")
  void itSoundsItsOwnMovement() {
    assertTrue(PORTCULLIS.soundsItsOwnMovement());
  }
}
