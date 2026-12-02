package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsHintTest {

  @TempDir Path configDirectory;

  private final List<Text> chat = new ArrayList<>();

  private Path path;
  private ClientStateManager state;

  @BeforeEach
  void setUp() {
    path = ClientStatePaths.in(configDirectory);
    state = new ClientStateManager(path);
    state.load();
  }

  @Test
  @DisplayName("the first join with Mod Menu installed points the player at the settings")
  void theFirstJoinShowsTheHint() {
    assertTrue(new SettingsHint(state, () -> true).offer(chat::add));

    assertEquals(1, chat.size());
    assertEquals(
        SettingsHint.MESSAGE_KEY, ((TranslatableTextContent) chat.get(0).getContent()).getKey());
  }

  @Test
  @DisplayName("once shown, the hint is remembered on disk and not shown again")
  void theHintIsShownOnce() {
    new SettingsHint(state, () -> true).offer(chat::add);
    final ClientStateManager reloaded = new ClientStateManager(path);
    reloaded.load();

    assertTrue(Files.exists(path));
    assertTrue(reloaded.get().configScreenHintShown());
    assertFalse(new SettingsHint(reloaded, () -> true).offer(chat::add));
    assertEquals(1, chat.size());
  }

  @Test
  @DisplayName("without Mod Menu there is no settings screen to point at, so nothing is said")
  void noModMenuNoHint() {
    assertFalse(new SettingsHint(state, () -> false).offer(chat::add));

    assertTrue(chat.isEmpty());
    assertFalse(state.get().configScreenHintShown());
  }

  @Test
  @DisplayName("turning the hint back on in the settings shows it again on the next join")
  void aReArmedHintShowsAgain() {
    new SettingsHint(state, () -> true).offer(chat::add);
    state.update(current -> current.withConfigScreenHintShown(false));

    assertTrue(new SettingsHint(state, () -> true).offer(chat::add));
    assertEquals(2, chat.size());
  }

  @Test
  @DisplayName("the hint has English text to say")
  void theHintHasEnglishText() {
    assertTrue(EnglishText.hasTextFor(SettingsHint.MESSAGE_KEY));
  }
}
