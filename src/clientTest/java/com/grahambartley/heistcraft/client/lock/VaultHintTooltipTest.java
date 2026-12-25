package com.grahambartley.heistcraft.client.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.font.TextHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultHintTooltipTest {

  private static final float LETTER = 6.0f;
  private static final TextHandler FONT = new TextHandler((letter, style) -> LETTER);

  private static List<Text> rows(final String hint) {
    return VaultHintTooltip.rows(FONT, Text.literal(hint).formatted(Formatting.GRAY));
  }

  @Test
  @DisplayName("a long hint is split into rows that fit, keeping every word and its colour")
  void longHint() {
    final String hint = "No muzzle flash, so guards far away do not know where you shot from";
    final List<Text> rows = rows(hint);
    assertTrue(rows.size() > 1);
    assertEquals(hint, rows.stream().map(Text::getString).collect(Collectors.joining(" ")));
    for (final Text row : rows) {
      assertTrue(FONT.getWidth(row) <= VaultHintTooltip.WIDTH, row.getString());
      assertEquals(Text.empty().formatted(Formatting.GRAY).getStyle(), row.getStyle());
    }
  }

  @Test
  @DisplayName("a short hint stays on one row")
  void shortHint() {
    assertEquals(
        List.of("Opens a lock"), rows("Opens a lock").stream().map(Text::getString).toList());
  }

  @Test
  @DisplayName("a hint with no spaces is split too")
  void withoutSpaces() {
    final String hint = "没有枪口火光".repeat(10);
    final List<Text> rows = rows(hint);
    assertEquals(hint, rows.stream().map(Text::getString).collect(Collectors.joining()));
    assertTrue(rows.stream().allMatch(row -> FONT.getWidth(row) <= VaultHintTooltip.WIDTH));
  }
}
