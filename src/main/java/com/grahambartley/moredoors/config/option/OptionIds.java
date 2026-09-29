package com.grahambartley.moredoors.config.option;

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

  public static List<String> segmentsAfter(final String sectionId, final String optionId) {
    final String prefix = sectionId + SEPARATOR;
    if (!optionId.startsWith(prefix)) {
      throw new IllegalArgumentException(
          "Option " + optionId + " does not belong to section " + sectionId);
    }
    return List.of(optionId.substring(prefix.length()).split("\\" + SEPARATOR));
  }
}
