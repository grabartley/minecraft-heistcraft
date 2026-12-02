package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.Settlement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.text.Text;

public final class ConfigDraft<S> {

  private final S original;
  private final Map<ConfigOption<S>, String> inputs = new LinkedHashMap<>();
  private Settlement<S> settlement;

  public ConfigDraft(final S original) {
    this.original = Objects.requireNonNull(original, "original");
    this.settlement = Settlement.of(original, Map.of());
  }

  public S original() {
    return original;
  }

  public S current() {
    return settlement.value();
  }

  public String valueOf(final ConfigOption<S> option) {
    return inputs.getOrDefault(option, option.displayValue(original));
  }

  public void set(final ConfigOption<S> option, final String value) {
    inputs.put(option, value);
    settle();
  }

  public void reset(final S defaults, final List<ConfigOption<S>> options) {
    inputs.clear();
    for (final ConfigOption<S> option : options) {
      inputs.put(option, option.displayValue(defaults));
    }
    settle();
  }

  public void revert() {
    inputs.clear();
    settle();
  }

  public Optional<Text> problemWith(final ConfigOption<S> option) {
    return Optional.ofNullable(settlement.problems().get(option));
  }

  public Optional<Text> firstProblem() {
    return settlement.firstProblem();
  }

  public boolean isDirty() {
    return !changes().isEmpty();
  }

  public boolean isStaleAgainst(final S latest) {
    return !isDirty() && !latest.equals(original);
  }

  public Map<String, String> changes() {
    final Map<String, String> changes = new LinkedHashMap<>();
    inputs.forEach(
        (option, value) -> {
          if (!value.equals(option.displayValue(original))) {
            changes.put(option.id(), value);
          }
        });
    return changes;
  }

  private void settle() {
    settlement = Settlement.of(original, inputs);
  }
}
