package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OptionTextsTest {

  @Test
  @DisplayName("an option's own texts are named after its id")
  void ownTexts() {
    final OptionTexts texts = OptionTexts.of("locks.pickMetal");

    assertEquals("heistcraft.config.option.locks.pickMetal", texts.label());
    assertEquals("heistcraft.config.option.locks.pickMetal.description", texts.description());
    assertEquals("heistcraft.config.choice.gold", texts.choice("gold"));
  }

  @Test
  @DisplayName("an option can take its choices from texts another mod ships")
  void borrowedTexts() {
    assertEquals("other.mode.fast", new OptionTexts("a", "b", "other.mode.").choice("fast"));
  }
}
