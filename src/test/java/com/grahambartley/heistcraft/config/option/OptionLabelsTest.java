package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class OptionLabelsTest {

  private static Stream<ConfigOption<HeistCraftConfig>> options() {
    return ServerConfigOptions.all().stream();
  }

  private static Stream<ConfigSection<HeistCraftConfig>> sections() {
    return ServerConfigOptions.sections().stream();
  }

  @Test
  @DisplayName("an option's keys are built from its id")
  void keysFollowTheId() {
    final ConfigOption<HeistCraftConfig> option =
        SizeOptions.section().option("size.minDoorHeight").orElseThrow();

    assertEquals("heistcraft.config.option.size.minDoorHeight", OptionLabels.optionKey(option));
    assertEquals(
        "heistcraft.config.option.size.minDoorHeight.description",
        OptionLabels.optionDescriptionKey(option));
    assertEquals(
        OptionLabels.optionKey(option),
        ((TranslatableTextContent) OptionLabels.option(option).getContent()).getKey());
  }

  @Test
  @DisplayName("a section's keys are built from its id")
  void sectionKeysFollowTheId() {
    assertEquals("heistcraft.config.section.locks", OptionLabels.sectionKey(LockOptions.section()));
    assertEquals(
        "heistcraft.config.section.locks.description",
        OptionLabels.sectionDescriptionKey(LockOptions.section()));
  }

  @ParameterizedTest
  @MethodSource("options")
  @DisplayName("every server option has an English label and description")
  void everyOptionHasEnglishText(final ConfigOption<HeistCraftConfig> option) {
    assertTrue(EnglishText.hasTextFor(OptionLabels.optionKey(option)), option.id());
    assertTrue(EnglishText.hasTextFor(OptionLabels.optionDescriptionKey(option)), option.id());
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("every server section has an English heading and description")
  void everySectionHasEnglishText(final ConfigSection<HeistCraftConfig> section) {
    assertTrue(EnglishText.hasTextFor(OptionLabels.sectionKey(section)), section.id());
    assertTrue(EnglishText.hasTextFor(OptionLabels.sectionDescriptionKey(section)), section.id());
  }

  @Test
  @DisplayName("a choice is named by its own key")
  void choiceKeys() {
    assertEquals("heistcraft.config.choice.iron", OptionLabels.choiceKey("iron"));
  }

  @Test
  @DisplayName("an option names its choices with its own texts")
  void choicesOfAnOption() {
    final ChoiceOption<String> option =
        new ChoiceOption<>(
            "test.mode",
            new OptionTexts("label", "description", "other.mode."),
            List.of("fast"),
            mode -> mode,
            (mode, picked) -> picked);

    assertEquals(
        "other.mode.fast",
        ((TranslatableTextContent) OptionLabels.choice(option, "fast").getContent()).getKey());
  }
}
