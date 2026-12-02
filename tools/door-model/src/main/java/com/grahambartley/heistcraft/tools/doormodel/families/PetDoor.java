package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import com.grahambartley.heistcraft.tools.doormodel.slice.SwingSet;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class PetDoor implements DoorFamily {

  public static final String STYLE = "pet_door";
  public static final String FLAP = "heistcraft:block/pet_door_flap";
  public static final List<String> FLAPS = List.of("shut", "forward", "back");
  public static final long FLAP_BAND = 64;
  public static final long DOOR_HEIGHT = 56;

  private final Path flapSource;

  public PetDoor(final Path flapSource) {
    this.flapSource = flapSource;
  }

  @Override
  public List<Path> sources() {
    return List.of(flapSource);
  }

  @Override
  public int slice(final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    final Map<String, Object> source = JsonReader.object(flapSource);
    int written = 0;
    final Project regular = Band.of(project, 0, DOOR_HEIGHT);
    for (final String seg : CellSlicer.SEGMENTS.keySet()) {
      for (final String col : CellSlicer.COLUMNS.keySet()) {
        written +=
            FramedSwing.write(STYLE, regular, seg, seg, col, STYLE + "_" + seg + "_" + col, out);
      }
    }
    final Project flapBand = Band.of(project, FLAP_BAND, 16);
    for (final String col : CellSlicer.COLUMNS.keySet()) {
      final Slots slots = new Slots();
      final String cell = DoorMaterials.panelTexture(STYLE, "bottom", col);
      slots.put(FLAP, "flap");
      final String panelSlot = slots.slotOr(cell, "panel");
      final List<Map<String, Object>> relief = CellSlicer.cell(flapBand, "bottom", col, "z", slots);
      final List<Map<String, Object>> elements = new ArrayList<>(PetFlap.pieces(source, panelSlot));
      elements.addAll(relief);
      written += SwingSet.write(out, STYLE + "_flap_" + col, elements, slots, cell);
    }
    final Slots flapSlots = new Slots();
    flapSlots.put(FLAP, "flap");
    BlockModels.write(
        out.resolve("mechanism/pet_flap.json"),
        BlockModels.model(List.of(PetFlap.leaf(source)), flapSlots, FLAP));
    return written + 1;
  }
}
