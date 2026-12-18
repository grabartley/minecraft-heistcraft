package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.leaf.FlapColumn;
import java.util.List;

public final class PetFlap {

  public static final String STYLE = "pet_door";
  public static final List<String> STATES = List.of("shut", "forward", "back");
  private static final boolean SOUTH_FACING_COLUMNS_RUN_RIGHTWARD = false;

  private PetFlap() {}

  public static boolean sitsAt(final int row, final int column, final int width) {
    return row == 0 && column == FlapColumn.of(width, SOUTH_FACING_COLUMNS_RUN_RIGHTWARD);
  }
}
