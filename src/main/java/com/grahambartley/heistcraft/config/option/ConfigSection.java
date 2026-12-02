package com.grahambartley.heistcraft.config.option;

import java.util.List;
import java.util.Optional;

public record ConfigSection<S>(String id, List<ConfigOption<S>> options) {

  public ConfigSection {
    OptionIds.require(id);
    options = List.copyOf(options);
    for (final ConfigOption<S> option : options) {
      OptionIds.requireBelongsTo(id, option.id());
    }
  }

  public Optional<ConfigOption<S>> option(final String optionId) {
    return options.stream().filter(option -> option.id().equals(optionId)).findFirst();
  }
}
