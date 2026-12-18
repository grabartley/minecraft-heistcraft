package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.families.PanelDoors;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class PanelPreview {

  public static final String DEFAULT_SIZES = "1x2,3x3,5x5";

  public record Options(
      String style,
      Path assets,
      List<Size> sizes,
      double progress,
      String wall,
      Optional<int[]> tint,
      Path out,
      Path vanilla) {}

  private PanelPreview() {}

  public static String render(final Options options) {
    final PanelDoors.PanelDoor door = PanelDoors.DOORS.get(options.style());
    if (door == null) {
      throw new IllegalArgumentException(
          options.style() + " is not a panel door. Panel doors: " + PanelDoors.DOORS.keySet());
    }
    final Stage stage = new Stage(options.assets(), options.vanilla());
    final String wall = options.wall() != null ? options.wall() : door.wall();
    long x = 0;
    for (final Size size : options.sizes()) {
      DoorStager.stageWall(stage, wall, size.width(), size.height(), x);
      if (door.motion() == PanelDoors.Motion.LOWER) {
        if (options.progress() != 0) {
          PanelStager.stageLowered(
              stage, options.style(), size.width(), size.height(), x, options.progress());
        } else {
          PanelStager.stageClosed(stage, options.style(), size.width(), size.height(), x);
        }
      } else {
        PanelStager.stageMoved(
            stage,
            options.style(),
            door.motion(),
            size.width(),
            size.height(),
            x,
            options.progress(),
            door.head());
      }
      x += (size.width() + 3L) * 16;
    }
    options
        .tint()
        .ifPresent(rgb -> TextureTint.apply(stage.textures(), options.style() + "_", rgb));
    return stage.save(options.out());
  }
}
