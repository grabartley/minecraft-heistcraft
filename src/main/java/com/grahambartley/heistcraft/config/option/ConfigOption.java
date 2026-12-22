package com.grahambartley.heistcraft.config.option;

public sealed interface ConfigOption<S> permits BooleanOption, ChoiceOption, IntOption {

  String id();

  default OptionTexts texts() {
    return OptionTexts.of(id());
  }

  String displayValue(S subject);

  ConfigChange<S> propose(S subject, String value);
}
