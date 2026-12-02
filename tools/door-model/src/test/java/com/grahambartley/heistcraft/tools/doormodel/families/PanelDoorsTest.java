package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PanelDoorsTest {

  @ParameterizedTest
  @CsvSource({
    "shoji_door,SLIDE,0,block/spruce_planks",
    "curtain_door,PART,0.0625,block/oak_planks",
    "automatic_door,PART,0.1875,block/smooth_stone",
    "portcullis_door,RISE,0,block/stone_bricks",
    "roller_shutter_door,RISE,0.25,block/bricks",
    "drawbridge_door,LOWER,0,block/stone_bricks"
  })
  void eachPanelDoorHasItsMotionHeadAndWall(
      final String style, final PanelDoors.Motion motion, final double head, final String wall) {
    assertEquals(new PanelDoors.PanelDoor(motion, head, wall), PanelDoors.DOORS.get(style));
  }

  @Test
  void listsOnlyThePanelDoors() {
    assertEquals(
        Set.of(
            "shoji_door",
            "curtain_door",
            "automatic_door",
            "portcullis_door",
            "roller_shutter_door",
            "drawbridge_door"),
        PanelDoors.DOORS.keySet());
  }
}
