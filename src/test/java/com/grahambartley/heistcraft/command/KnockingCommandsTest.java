package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class KnockingCommandsTest {

  private static final KnockingCommands COMMANDS = new KnockingCommands(null);
  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withKnocking(
          new KnockingConfig(new KnockConfig(false, 12, 60), new DoorbellConfig(true, 30, 45, 90)));

  private static TranslatableTextContent statusOf(final int line) {
    final List<Text> lines = COMMANDS.statusLines(CUSTOM);
    assertEquals(2, lines.size());
    return (TranslatableTextContent) lines.get(line).getContent();
  }

  @Test
  @DisplayName("the knocking status line reports the switch, radius, and volume in force")
  void reportsEveryKnockOption() {
    final TranslatableTextContent line = statusOf(0);

    assertEquals(KnockingCommands.KNOCK_STATUS_KEY, line.getKey());
    assertEquals("false", line.getArgs()[0]);
    assertEquals(12, line.getArgs()[1]);
    assertEquals(60, line.getArgs()[2]);
  }

  @Test
  @DisplayName("the doorbell status line reports the switch, radius, volume, and cooldown")
  void reportsEveryDoorbellOption() {
    final TranslatableTextContent line = statusOf(1);

    assertEquals(KnockingCommands.DOORBELL_STATUS_KEY, line.getKey());
    assertEquals("true", line.getArgs()[0]);
    assertEquals(30, line.getArgs()[1]);
    assertEquals(45, line.getArgs()[2]);
    assertEquals(90, line.getArgs()[3]);
  }

  @ParameterizedTest
  @ValueSource(strings = {KnockingCommands.KNOCK_STATUS_KEY, KnockingCommands.DOORBELL_STATUS_KEY})
  @DisplayName("each status line has English text to report with")
  void everyStatusLineHasEnglishText(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
  }

  @Test
  @DisplayName("the command node is named after the knocking section")
  void theNodeIsNamedAfterTheSection() {
    assertEquals("knocking", KnockingCommands.NODE);
  }
}
