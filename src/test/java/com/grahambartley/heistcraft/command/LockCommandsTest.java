package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickingConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockCommandsTest {

  private static final LockCommands COMMANDS = new LockCommands(null);

  private static TranslatableTextContent statusOf(final HeistCraftConfig config, final int line) {
    final List<Text> lines = COMMANDS.statusLines(config);
    assertEquals(2, lines.size());
    return (TranslatableTextContent) lines.get(line).getContent();
  }

  @Test
  @DisplayName("the lock status line reports every lock option in force")
  void reportsEveryOption() {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT.withLocks(
            LockConfig.DEFAULT
                .withLockpickingEnabled(false)
                .withKeyringCapacity(7)
                .withDropLockOnBreak(false));

    final TranslatableTextContent line = statusOf(config, 0);

    assertEquals(LockCommands.STATUS_KEY, line.getKey());
    assertEquals("true", line.getArgs()[0]);
    assertEquals("false", line.getArgs()[1]);
    assertEquals(7, line.getArgs()[2]);
    assertEquals("false", line.getArgs()[3]);
  }

  @Test
  @DisplayName("the picking status line reports every tier duration and the minigame switch")
  void reportsEveryPickingOption() {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT.withLocks(
            LockConfig.DEFAULT.withPicking(
                PickingConfig.DEFAULT.withDurations(new PickDurations(20, 30, 40, 50))));

    final TranslatableTextContent line = statusOf(config, 1);

    assertEquals(LockCommands.PICKING_STATUS_KEY, line.getKey());
    assertEquals(20, line.getArgs()[0]);
    assertEquals(30, line.getArgs()[1]);
    assertEquals(40, line.getArgs()[2]);
    assertEquals(50, line.getArgs()[3]);
    assertEquals("true", line.getArgs()[4]);
  }

  @Test
  @DisplayName("the picking status line has English text to report with")
  void thePickingStatusLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(LockCommands.PICKING_STATUS_KEY),
        "No shipped text for " + LockCommands.PICKING_STATUS_KEY);
  }

  @Test
  @DisplayName("the lock status line has English text to report with")
  void theStatusLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(LockCommands.STATUS_KEY),
        "No shipped text for " + LockCommands.STATUS_KEY);
  }
}
