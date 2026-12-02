package com.grahambartley.heistcraft.tools.doormodel.families;

import java.nio.file.Path;
import java.util.Optional;

public final class DoorFamilies {

  private DoorFamilies() {}

  public static Optional<DoorFamily> of(final String style, final Path artRoot) {
    return Optional.ofNullable(
        switch (style) {
          case DutchDoor.STYLE -> new DutchDoor();
          case PetDoor.STYLE ->
              new PetDoor(artRoot.resolve(PetDoor.STYLE + "/source/flap_cut_source.json"));
          case BookshelfDoor.STYLE -> new BookshelfDoor();
          case SaloonDoor.STYLE -> new SaloonDoor();
          case StainedGlassDoor.STYLE -> new StainedGlassDoor();
          case CamouflageDoor.STYLE -> new CamouflageDoor();
          default ->
              PanelDoors.DOORS.containsKey(style)
                  ? new PanelDoorFamily(style, PanelDoors.DOORS.get(style).head())
                  : null;
        });
  }
}
