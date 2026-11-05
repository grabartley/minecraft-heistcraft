package com.grahambartley.moredoors.tools.doormodel.preview;

import com.grahambartley.moredoors.tools.doormodel.ArtFolder;
import java.nio.file.Path;
import java.util.List;

public final class DoorPreview {

  public static final String DEFAULT_SIZES = "1x2,2x3,3x3,4x4,5x5";

  public record Options(
      String style,
      Path assets,
      List<Size> sizes,
      boolean open,
      boolean split,
      String wall,
      Path out,
      Path vanilla) {

    public static Options defaults(final String style, final Path assets) {
      return new Options(
          style,
          assets,
          Size.parseList(DEFAULT_SIZES),
          false,
          true,
          null,
          ArtFolder.preview(style),
          ArtFolder.vanilla());
    }
  }

  private DoorPreview() {}

  public static String render(final Options options) {
    final Stage stage = new Stage(options.assets(), options.vanilla());
    long x = 0;
    for (final Size size : options.sizes()) {
      DoorStager.stageDoor(
          stage, options.style(), size.width(), size.height(), x, options.open(), options.split());
      if (options.wall() != null) {
        DoorStager.stageWall(stage, options.wall(), size.width(), size.height(), x);
      }
      x += (size.width() + (options.wall() != null ? 3L : 1L)) * 16;
    }
    return stage.save(options.out());
  }
}
