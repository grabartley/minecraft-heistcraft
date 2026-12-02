package com.grahambartley.heistcraft.config.option;

import java.util.List;

public final class OptionIds {

  public static final String SEPARATOR = ".";

  private OptionIds() {}

  public static String require(final String id) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Config option id must not be blank");
    }
    return id;
  }

  public static String of(final String sectionId, final String... segments) {
    return String.join(SEPARATOR, sectionId, String.join(SEPARATOR, segments));
  }

  public static void requireBelongsTo(final String sectionId, final String optionId) {
    if (!optionId.startsWith(sectionId + SEPARATOR)) {
      throw new IllegalArgumentException(
          "Option " + optionId + " does not belong to section " + sectionId);
    }
  }

  public static List<String> segmentsAfter(final String sectionId, final String optionId) {
    requireBelongsTo(sectionId, optionId);
    return List.of(optionId.substring((sectionId + SEPARATOR).length()).split("\\" + SEPARATOR));
  }
}
