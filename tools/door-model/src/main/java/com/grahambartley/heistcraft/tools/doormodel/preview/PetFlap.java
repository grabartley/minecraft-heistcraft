package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.util.List;

public final class PetFlap {

  public static final String STYLE = "pet_door";
  public static final List<String> STATES = List.of("shut", "forward", "back");

  private PetFlap() {}

  public static boolean sitsAt(final int row, final int column, final int width) {
    return row == 0 && column == width / 2;
  }
}
