package com.grahambartley.moredoors.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.client.config.ClientState;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoreDoorsConfigScreenTest {

  private static MoreDoorsConfigScreen screenOver(final MoreDoorsConfigScreen parent) {
    return new MoreDoorsConfigScreen(
        parent, ServerConfigAccess.EDITABLE, MoreDoorsConfig.DEFAULT, ClientState.DEFAULT);
  }

  @Test
  @DisplayName("the screen is titled as the More Doors settings")
  void wearsItsTitle() {
    assertEquals(
        MoreDoorsConfigScreen.TITLE_KEY,
        ((TranslatableTextContent) screenOver(null).getTitle().getContent()).getKey());
  }

  @Test
  @DisplayName("the screen returns to whichever screen opened it")
  void remembersItsParent() {
    final MoreDoorsConfigScreen opener = screenOver(null);

    assertSame(opener, screenOver(opener).parent());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        MoreDoorsConfigScreen.TITLE_KEY,
        MoreDoorsConfigScreen.RESET_KEY,
        MoreDoorsConfigScreen.SAVE_FAILED_KEY
      })
  @DisplayName("everything the screen says of its own has English text")
  void everyLineHasEnglishText(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
  }
}
