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

  @Test
  @DisplayName("the lock status line reports the keyring capacity in force")
  void reportsTheKeyringCapacity() {
    final MoreDoorsConfig config =
        MoreDoorsConfig.DEFAULT.withLocks(LockConfig.DEFAULT.withKeyringCapacity(7));

    final List<Text> lines = COMMANDS.statusLines(config);

    assertEquals(1, lines.size());
    final TranslatableTextContent line = (TranslatableTextContent) lines.get(0).getContent();
    assertEquals(LockCommands.STATUS_KEY, line.getKey());
    assertEquals(7, line.getArgs()[0]);
  }

  @Test
  @DisplayName("the lock node and its option are named the way the config file names them")
  void namesItsOptionAfterTheConfig() {
    assertEquals("locks", LockCommands.NODE);
    assertEquals("keyringCapacity", LockCommands.KEYRING_CAPACITY_OPTION);
  }

  @Test
  @DisplayName("the lock status line has English text to report with")
  void theStatusLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(LockCommands.STATUS_KEY),
        "No shipped text for " + LockCommands.STATUS_KEY);
  }
}
