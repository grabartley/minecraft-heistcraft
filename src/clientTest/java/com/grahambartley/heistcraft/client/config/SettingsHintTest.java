package com.grahambartley.heistcraft.client.config;

import java.util.function.Consumer;
import net.minecraft.text.Text;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

class SettingsHintTest {

  @ParameterizedTest(name = "wanted {0}, Mod Menu {1}")
  @CsvSource({"true,true,1", "true,false,0", "false,true,0", "false,false,0"})
  @DisplayName("a player who wants the hint and has Mod Menu is pointed at the settings once")
  void offersTheHint(final boolean wanted, final boolean modMenu, final int times) {
    final Runnable shown = Mockito.mock();
    final Consumer<Text> chat = Mockito.mock();

    new SettingsHint(() -> wanted, () -> modMenu, shown).offer(chat);

    Mockito.verify(chat, Mockito.times(times)).accept(Text.translatable(SettingsHint.MESSAGE_KEY));
    Mockito.verify(shown, Mockito.times(times)).run();
  }
}
