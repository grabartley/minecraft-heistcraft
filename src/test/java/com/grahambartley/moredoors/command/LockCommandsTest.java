package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockCommandsTest {

  private static final LockCommands COMMANDS = new LockCommands(null);

  private static TranslatableTextContent statusOf(final MoreDoorsConfig config) {
    final List<Text> lines = COMMANDS.statusLines(config);
    assertEquals(1, lines.size());
    return (TranslatableTextContent) lines.get(0).getContent();
  }

  @Test
  @DisplayName("the lock status line reports every lock option in force")
  void reportsEveryOption() {
    final MoreDoorsConfig config =
        MoreDoorsConfig.DEFAULT.withLocks(new LockConfig(true, false, 7, false));

    final TranslatableTextContent line = statusOf(config);

    assertEquals(LockCommands.STATUS_KEY, line.getKey());
    assertEquals("true", line.getArgs()[0]);
    assertEquals("false", line.getArgs()[1]);
    assertEquals(7, line.getArgs()[2]);
    assertEquals("false", line.getArgs()[3]);
  }

  @Test
  @DisplayName("the lock node and its options are named the way the config file names them")
  void namesItsOptionsAfterTheConfig() {
    assertEquals("locks", LockCommands.NODE);
    assertEquals("keyringCapacity", LockCommands.KEYRING_CAPACITY_OPTION);
    assertEquals("locksEnabled", LockCommands.LOCKS_ENABLED_OPTION);
    assertEquals("lockpickingEnabled", LockCommands.LOCKPICKING_ENABLED_OPTION);
    assertEquals("dropLockOnBreak", LockCommands.DROP_LOCK_ON_BREAK_OPTION);
  }

  @Test
  @DisplayName("the lock status line has English text to report with")
  void theStatusLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(LockCommands.STATUS_KEY),
        "No shipped text for " + LockCommands.STATUS_KEY);
  }
}
