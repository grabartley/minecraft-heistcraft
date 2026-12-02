package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigSectionTest {

  private static final BooleanOption<Boolean> FLAG =
      new BooleanOption<>("test.flag", subject -> subject, (subject, value) -> value);

  @Test
  @DisplayName("a section finds its own options by id")
  void findsItsOptions() {
    final ConfigSection<Boolean> section = new ConfigSection<>("test", List.of(FLAG));

    assertEquals(Optional.of(FLAG), section.option("test.flag"));
    assertEquals(Optional.empty(), section.option("test.other"));
  }

  @Test
  @DisplayName("a section keeps its own copy of the option list")
  void copiesItsOptions() {
    final List<ConfigOption<Boolean>> options = new ArrayList<>(List.of(FLAG));
    final ConfigSection<Boolean> section = new ConfigSection<>("test", options);

    options.clear();

    assertEquals(List.of(FLAG), section.options());
  }

  @Test
  @DisplayName("a section cannot hold an option named under another section")
  void refusesAForeignOption() {
    assertThrows(IllegalArgumentException.class, () -> new ConfigSection<>("size", List.of(FLAG)));
  }

  @Test
  @DisplayName("a section with a blank id cannot be built")
  void refusesABlankId() {
    assertThrows(IllegalArgumentException.class, () -> new ConfigSection<Boolean>("", List.of()));
  }
}
