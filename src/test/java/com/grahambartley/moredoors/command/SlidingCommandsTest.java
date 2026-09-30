package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class SlidingCommandsTest {

  private static final SlidingCommands COMMANDS = new SlidingCommands(null);

  @Test
  @DisplayName("the status line reports the sliding switch and slide time in force")
  void reportsEverySlidingOption() {
    final List<Text> lines =
        COMMANDS.statusLines(
            MoreDoorsConfig.DEFAULT.withSlidingDoors(new SlidingDoorConfig(false, 25)));

    assertEquals(1, lines.size());
    final TranslatableTextContent line = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(SlidingCommands.STATUS_KEY, line.getKey());
    assertEquals("false", line.getArgs()[0]);
    assertEquals(25, line.getArgs()[1]);
  }

  @Test
  @DisplayName("the status line has English text to report with")
  void theStatusLineHasEnglishText() {
    assertTrue(EnglishText.hasTextFor(SlidingCommands.STATUS_KEY));
  }

  @Test
  @DisplayName("the command node is named after the sliding section")
  void theNodeIsNamedAfterTheSection() {
    assertEquals("sliding", SlidingCommands.NODE);
  }
}
