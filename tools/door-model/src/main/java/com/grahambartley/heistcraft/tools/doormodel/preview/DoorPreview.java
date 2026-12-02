package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.families.PetDoor;
import java.nio.file.Path;
import java.util.List;

public final class DoorPreview {

  public static final String DEFAULT_SIZES = "1x2,2x3,3x3,4x4,5x5";
  public static final String DEFAULT_FLAP = PetDoor.FLAPS.get(0);

  public record Options(
      String style,
      Path assets,
      List<Size> sizes,
      Opening opening,
      boolean split,
      String wall,
      List<String> dyes,
      String flap,
      boolean mechanism,
      Path out,
      Path vanilla) {

    public static Options defaults(final String style, final Path assets) {
      return new Options(
          style,
          assets,
          Size.parseList(DEFAULT_SIZES),
          Opening.CLOSED,
          true,
          null,
          List.of(),
          DEFAULT_FLAP,
          false,
          ArtFolder.preview(style),
          ArtFolder.vanilla());
    }
  }

  private DoorPreview() {}

  public static String render(final Options options) {
    final Stage stage = new Stage(options.assets(), options.vanilla());
    final CellState cellState = CellState.forStyle(options.style(), options.flap());
    long x = 0;
    for (int i = 0; i < options.sizes().size(); i++) {
      final Size size = options.sizes().get(i);
      stage.useSwap(
          options.dyes().isEmpty() ? ModelSwap.NONE : ModelSwap.dye(options.dyes().get(i)));
      DoorStager.stageDoor(
          stage,
          options.style(),
          size.width(),
          size.height(),
          x,
          options.opening(),
          options.split(),
          cellState);
      if (options.mechanism()) {
        VaultMechanism.stage(stage, size.width(), size.height(), x);
      }
      if (options.wall() != null) {
        DoorStager.stageWall(stage, options.wall(), size.width(), size.height(), x);
      }
      x += (size.width() + (options.wall() != null ? 3L : 1L)) * 16;
    }
    stage.useSwap(ModelSwap.NONE);
    return stage.save(options.out());
  }
}
