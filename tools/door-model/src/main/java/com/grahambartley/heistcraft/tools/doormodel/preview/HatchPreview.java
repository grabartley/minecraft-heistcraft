package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.nio.file.Path;
import java.util.List;

public final class HatchPreview {

  public static final String DEFAULT_SIZES = "1x1,2x2,3x3,4x4,5x5";
  public static final String DEFAULT_FLOOR = "block/oak_planks";
  public static final String DEFAULT_WALL = "block/stone_bricks";
  public static final int DEFAULT_RING = 2;
  public static final int DEFAULT_SHAFT = 2;

  public record Options(
      String style,
      Path assets,
      List<Size> sizes,
      double degrees,
      boolean split,
      String floor,
      String wall,
      int ring,
      int shaft,
      boolean underside,
      Path out,
      Path vanilla) {

    public static Options defaults(final String style, final Path assets) {
      return new Options(
          style,
          assets,
          Size.parseList(DEFAULT_SIZES),
          0.0,
          true,
          DEFAULT_FLOOR,
          DEFAULT_WALL,
          DEFAULT_RING,
          DEFAULT_SHAFT,
          false,
          ArtFolder.preview(style),
          ArtFolder.vanilla());
    }
  }

  private HatchPreview() {}

  public static String render(final Options options) {
    final Stage stage = new Stage(options.assets(), options.vanilla());
    long x = 0;
    for (final Size size : options.sizes()) {
      HatchStager.stageHatch(
          stage,
          options.style(),
          size.width(),
          size.height(),
          x,
          options.degrees(),
          options.split());
      HatchStager.stageFloor(
          stage,
          options.floor(),
          options.wall(),
          x,
          size.width(),
          size.height(),
          options.ring(),
          options.underside() ? 0 : options.shaft());
      x += (size.width() + 2L * options.ring() + 1) * 16;
    }
    if (options.underside()) {
      Underside.flip(stage, Docs.numbers(x / 2.0, 8L, 24L));
    }
    stage.elements().removeIf(cube -> Py.truthy(cube.get("hidden")));
    return stage.save(options.out());
  }
}
