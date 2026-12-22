package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.client.config.ClientSettings;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HeistCraftConfigScreenTest {

  private static HeistCraftConfigScreen screenOver(final HeistCraftConfigScreen parent) {
    return new HeistCraftConfigScreen(
        parent, ServerConfigAccess.EDITABLE, HeistCraftConfig.DEFAULT, ClientSettings.DEFAULT);
  }

  @Test
  @DisplayName("the screen is titled as the HeistCraft settings")
  void wearsItsTitle() {
    assertEquals(
        HeistCraftConfigScreen.TITLE_KEY,
        ((TranslatableTextContent) screenOver(null).getTitle().getContent()).getKey());
  }

  @Test
  @DisplayName("the screen returns to whichever screen opened it")
  void remembersItsParent() {
    final HeistCraftConfigScreen opener = screenOver(null);

    assertSame(opener, screenOver(opener).parent());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        HeistCraftConfigScreen.TITLE_KEY,
        HeistCraftConfigScreen.RESET_KEY,
        HeistCraftConfigScreen.SAVE_FAILED_KEY
      })
  @DisplayName("everything the screen says of its own has English text")
  void everyLineHasEnglishText(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
  }
}
