package com.grahambartley.heistcraft.tools.doormodel.families;

import java.util.Map;

public final class PanelDoors {

  public enum Motion {
    SLIDE,
    PART,
    RISE,
    LOWER
  }

  public record PanelDoor(Motion motion, double head, String wall) {

    private static final long ALONG_ITS_WIDTH = 270;
    private static final long LIKE_A_LEAF = 90;

    public long southTurn() {
      return motion == Motion.LOWER ? LIKE_A_LEAF : ALONG_ITS_WIDTH;
    }
  }

  public static final Map<String, PanelDoor> DOORS =
      Map.of(
          "shoji_door", new PanelDoor(Motion.SLIDE, 0, "block/spruce_planks"),
          "curtain_door", new PanelDoor(Motion.PART, 1.0 / 16, "block/oak_planks"),
          "automatic_door", new PanelDoor(Motion.PART, 3.0 / 16, "block/smooth_stone"),
          "portcullis_door", new PanelDoor(Motion.RISE, 0, "block/stone_bricks"),
          "roller_shutter_door", new PanelDoor(Motion.RISE, 0.25, "block/bricks"),
          "drawbridge_door", new PanelDoor(Motion.LOWER, 0, "block/stone_bricks"));

  private PanelDoors() {}
}
