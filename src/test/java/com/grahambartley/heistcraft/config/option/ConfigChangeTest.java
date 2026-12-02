package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigChangeTest {

  @Test
  @DisplayName("with no rule broken, the change is accepted with the value it builds")
  void acceptsWhenNoRuleBreaks() {
    assertEquals(ConfigChange.accepted(7), ConfigChange.unless(Optional.empty(), () -> 7));
  }

  @Test
  @DisplayName(
      "with a rule broken, the change is refused with that rule and the value is never built")
  void refusesWithTheBrokenRule() {
    final AtomicBoolean built = new AtomicBoolean();

    final ConfigChange<Integer> change =
        ConfigChange.unless(
            Optional.of("heistcraft.bounds.height_below_floor"),
            () -> {
              built.set(true);
              return 7;
            });

    final Text reason = assertInstanceOf(ConfigChange.Rejected.class, change).reason();
    assertEquals(
        "heistcraft.bounds.height_below_floor",
        assertInstanceOf(TranslatableTextContent.class, reason.getContent()).getKey());
    assertFalse(built.get());
  }
}
