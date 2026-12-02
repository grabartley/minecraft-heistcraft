package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Path;
import java.util.List;

public final class DutchDoor implements DoorFamily {

  public static final String STYLE = "dutch_door";
  public static final List<String> ROWS =
      List.of(
          "bottom_none",
          "bottom_below",
          "middle_none",
          "middle_below",
          "middle_above",
          "top_none",
          "top_above");
  public static final long BAND = 64;

  @Override
  public int slice(final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    int written = 0;
    for (int k = 0; k < ROWS.size(); k++) {
      final String row = ROWS.get(k);
      final String seg = row.substring(0, row.indexOf('_'));
      final Project part = Band.of(project, k * BAND, 16);
      for (final String col : CellSlicer.COLUMNS.keySet()) {
        written +=
            FramedSwing.write(STYLE, part, "bottom", seg, col, STYLE + "_" + row + "_" + col, out);
      }
    }
    return written;
  }
}
