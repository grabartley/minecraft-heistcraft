package com.grahambartley.heistcraft.dye;

import java.util.Optional;
import net.minecraft.util.DyeColor;
import net.minecraft.util.StringIdentifiable;

public enum DoorDye implements StringIdentifiable {
  UNDYED(null),
  WHITE(DyeColor.WHITE),
  ORANGE(DyeColor.ORANGE),
  MAGENTA(DyeColor.MAGENTA),
  LIGHT_BLUE(DyeColor.LIGHT_BLUE),
  YELLOW(DyeColor.YELLOW),
  LIME(DyeColor.LIME),
  PINK(DyeColor.PINK),
  GRAY(DyeColor.GRAY),
  LIGHT_GRAY(DyeColor.LIGHT_GRAY),
  CYAN(DyeColor.CYAN),
  PURPLE(DyeColor.PURPLE),
  BLUE(DyeColor.BLUE),
  BROWN(DyeColor.BROWN),
  GREEN(DyeColor.GREEN),
  RED(DyeColor.RED),
  BLACK(DyeColor.BLACK);

  private static final String UNDYED_NAME = "undyed";

  private final DyeColor color;

  DoorDye(final DyeColor color) {
    this.color = color;
  }

  public static DoorDye of(final DyeColor color) {
    if (color == null) {
      return UNDYED;
    }
    for (final DoorDye dye : values()) {
      if (dye.color == color) {
        return dye;
      }
    }
    throw new IllegalArgumentException("No door dye for " + color);
  }

  public static DoorDye named(final String name) {
    for (final DoorDye dye : values()) {
      if (dye.asString().equals(name)) {
        return dye;
      }
    }
    return UNDYED;
  }

  public Optional<DyeColor> color() {
    return Optional.ofNullable(color);
  }

  @Override
  public String asString() {
    return color == null ? UNDYED_NAME : color.getName();
  }
}
