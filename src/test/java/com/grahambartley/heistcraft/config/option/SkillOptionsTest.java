package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkillOptionsTest {

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return SkillOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({"skills.skillsEnabled, true, false", "skills.skillXpScale, 100, 250"})
  @DisplayName("each option has its default and writes its own value")
  void readsAndWrites(final String id, final String usual, final String written) {
    assertEquals(usual, option(id).displayValue(HeistCraftConfig.DEFAULT));
    OptionWrites.assertWrites(option(id), HeistCraftConfig.DEFAULT, written);
  }

  @Test
  @DisplayName("the section is the skills section and holds its two options in order")
  void sectionIsSkills() {
    assertEquals("skills", SkillOptions.section().id());
    assertEquals(
        List.of("skills.skillsEnabled", "skills.skillXpScale"),
        SkillOptions.options().stream().map(ConfigOption::id).toList());
  }
}
