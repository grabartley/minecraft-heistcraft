package com.grahambartley.heistcraft.config.option;

import net.minecraft.text.Text;

public final class OptionLabels {

  public static final String OPTION_PREFIX = "heistcraft.config.option.";
  public static final String SECTION_PREFIX = "heistcraft.config.section.";
  public static final String CHOICE_PREFIX = "heistcraft.config.choice.";
  public static final String DESCRIPTION_SUFFIX = ".description";

  private OptionLabels() {}

  public static String optionKey(final ConfigOption<?> option) {
    return option.texts().label();
  }

  public static String optionDescriptionKey(final ConfigOption<?> option) {
    return option.texts().description();
  }

  public static String sectionKey(final ConfigSection<?> section) {
    return SECTION_PREFIX + section.id();
  }

  public static String sectionDescriptionKey(final ConfigSection<?> section) {
    return sectionKey(section) + DESCRIPTION_SUFFIX;
  }

  public static String choiceKey(final String choice) {
    return CHOICE_PREFIX + choice;
  }

  public static Text choice(final String choice) {
    return Text.translatable(choiceKey(choice));
  }

  public static Text choice(final ConfigOption<?> option, final String choice) {
    return Text.translatable(option.texts().choice(choice));
  }

  public static Text option(final ConfigOption<?> option) {
    return Text.translatable(optionKey(option));
  }

  public static Text optionDescription(final ConfigOption<?> option) {
    return Text.translatable(optionDescriptionKey(option));
  }

  public static Text section(final ConfigSection<?> section) {
    return Text.translatable(sectionKey(section));
  }

  public static Text sectionDescription(final ConfigSection<?> section) {
    return Text.translatable(sectionDescriptionKey(section));
  }
}
