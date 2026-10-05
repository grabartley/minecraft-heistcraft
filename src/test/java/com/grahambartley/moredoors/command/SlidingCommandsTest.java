package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.AutomaticDoorConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SlidingCommandsTest {

  private static final SlidingCommands COMMANDS = new SlidingCommands(null);

  @Test
  @DisplayName("the status lines report the sliding and automatic door options in force")
  void reportsEverySlidingOption() {
    final List<Text> lines =
        COMMANDS.statusLines(
            MoreDoorsConfig.DEFAULT.withSlidingDoors(
                new SlidingDoorConfig(false, 25, new AutomaticDoorConfig(false, 6))));

    assertEquals(2, lines.size());
    final TranslatableTextContent sliding = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(SlidingCommands.STATUS_KEY, sliding.getKey());
    assertEquals("false", sliding.getArgs()[0]);
    assertEquals(25, sliding.getArgs()[1]);
    final TranslatableTextContent automatic = (TranslatableTextContent) lines.get(1).getContent();
    assertEquals(SlidingCommands.AUTOMATIC_STATUS_KEY, automatic.getKey());
    assertEquals("false", automatic.getArgs()[0]);
    assertEquals(6, automatic.getArgs()[1]);
  }

  @ParameterizedTest
  @ValueSource(strings = {SlidingCommands.STATUS_KEY, SlidingCommands.AUTOMATIC_STATUS_KEY})
  @DisplayName("each status line has English text to report with")
  void theStatusLinesHaveEnglishText(final String key) {
    assertTrue(EnglishText.hasTextFor(key));
  }

  @Test
  @DisplayName("the command node is named after the sliding section")
  void theNodeIsNamedAfterTheSection() {
    assertEquals("sliding", SlidingCommands.NODE);
  }
}
