package com.grahambartley.heistcraft.client.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.dye.DoorDye;
import net.minecraft.util.DyeColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DyedDoorTintsTest {

  @ParameterizedTest
  @EnumSource(DyeColor.class)
  @DisplayName("the glass layer takes the colour of the dye")
  void theGlassTakesTheDyeColour(final DyeColor color) {
    assertEquals(color.getEntityColor(), DyedDoorTints.tint(DyedDoorTints.GLASS_LAYER, color));
  }

  @Test
  @DisplayName("undyed glass and the frame layer are drawn as painted")
  void undyedGlassAndFrameAreUntinted() {
    assertEquals(DyedDoorTints.UNTINTED, DyedDoorTints.tint(DyedDoorTints.GLASS_LAYER, null));
    assertEquals(DyedDoorTints.UNTINTED, DyedDoorTints.tint(0, DyeColor.RED));
  }

  @ParameterizedTest
  @EnumSource(DyeColor.class)
  @DisplayName("a dyed cell in the world is drawn in its dye's colour")
  void aDyedCellIsDrawnInItsColour(final DyeColor color) {
    assertEquals(color.getEntityColor(), DyedDoorTints.blockTint(DoorDye.of(color)));
  }

  @Test
  @DisplayName("an undyed cell in the world is drawn as painted")
  void anUndyedCellIsUntinted() {
    assertEquals(DyedDoorTints.UNTINTED, DyedDoorTints.blockTint(DoorDye.UNDYED));
  }
}
