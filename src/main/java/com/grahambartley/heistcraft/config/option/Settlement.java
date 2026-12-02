package com.grahambartley.heistcraft.config.option;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.text.Text;

public record Settlement<S>(S value, Map<ConfigOption<S>, Text> problems) {

  public Settlement {
    problems = Collections.unmodifiableMap(new LinkedHashMap<>(problems));
  }

  public static <S> Settlement<S> of(final S base, final Map<ConfigOption<S>, String> inputs) {
    S current = base;
    final Map<ConfigOption<S>, String> remaining = new LinkedHashMap<>(inputs);
    final Map<ConfigOption<S>, Text> problems = new LinkedHashMap<>();
    boolean progressed = true;
    while (progressed && !remaining.isEmpty()) {
      progressed = false;
      problems.clear();
      final Iterator<Map.Entry<ConfigOption<S>, String>> pending = remaining.entrySet().iterator();
      while (pending.hasNext()) {
        final Map.Entry<ConfigOption<S>, String> input = pending.next();
        switch (input.getKey().propose(current, input.getValue())) {
          case ConfigChange.Accepted<S> accepted -> {
            current = accepted.value();
            pending.remove();
            progressed = true;
          }
          case ConfigChange.Rejected<S> rejected -> problems.put(input.getKey(), rejected.reason());
        }
      }
    }
    return new Settlement<>(current, problems);
  }

  public boolean settled() {
    return problems.isEmpty();
  }

  public Optional<Text> firstProblem() {
    return problems.values().stream().findFirst();
  }

  public ConfigChange<S> asChange() {
    return firstProblem()
        .<ConfigChange<S>>map(ConfigChange::rejected)
        .orElseGet(() -> ConfigChange.accepted(value));
  }
}
