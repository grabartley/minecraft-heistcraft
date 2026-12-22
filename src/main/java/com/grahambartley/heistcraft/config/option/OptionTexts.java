package com.grahambartley.heistcraft.config.option;

public record OptionTexts(String label, String description, String choicePrefix) {

  public static OptionTexts of(final String optionId) {
    final String label = OptionLabels.OPTION_PREFIX + optionId;
    return new OptionTexts(
        label, label + OptionLabels.DESCRIPTION_SUFFIX, OptionLabels.CHOICE_PREFIX);
  }

  public String choice(final String choice) {
    return choicePrefix + choice;
  }
}
