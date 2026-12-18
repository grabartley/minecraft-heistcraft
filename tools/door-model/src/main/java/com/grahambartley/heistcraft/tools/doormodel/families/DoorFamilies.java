package com.grahambartley.heistcraft.tools.doormodel.families;

import java.util.Optional;

public final class DoorFamilies {

  private DoorFamilies() {}

  public static Optional<DoorFamily> of(final String style) {
    return Optional.ofNullable(
        switch (style) {
          case BookshelfDoor.STYLE -> new BookshelfDoor();
          case SaloonDoor.STYLE -> new SaloonDoor();
          case CamouflageDoor.STYLE -> new CamouflageDoor();
          default -> null;
        });
  }
}
