package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Mirror;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class BookshelfDoor implements DoorFamily {

  public static final String STYLE = "bookshelf_door";
  public static final String PARTICLE = "minecraft:block/bookshelf";

  @Override
  public int slice(final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    int written = 0;
    for (final String seg : CellSlicer.SEGMENTS.keySet()) {
      final Slots slots = new Slots();
      final List<Map<String, Object>> elements = CellSlicer.cell(project, seg, "only", "z", slots);
      final Map<String, Object> straight = BlockModels.model(elements, slots, PARTICLE);
      final Map<String, Object> mirrored =
          BlockModels.model(elements.stream().map(Mirror::z).toList(), slots, PARTICLE);
      BlockModels.write(out.resolve(STYLE + "_" + seg + "_right_open.json"), straight);
      BlockModels.write(out.resolve(STYLE + "_" + seg + "_left_open.json"), mirrored);
      written += 2;
    }
    return written;
  }
}
