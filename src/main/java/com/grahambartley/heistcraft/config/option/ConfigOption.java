package com.grahambartley.heistcraft.config.option;

public sealed interface ConfigOption<S> permits BooleanOption, ChoiceOption, IntOption {

  String id();

  String displayValue(S subject);

  ConfigChange<S> propose(S subject, String value);
}
