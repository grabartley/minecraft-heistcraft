package com.grahambartley.heistcraft.client.config;

import com.grahambartley.heistcraft.config.PlayerSettings;
import com.grahambartley.shared.config.client.api.ClientSettings;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

public final class SettingsHint {

  public static final String MESSAGE_KEY = "heistcraft.config.settings_hint";
  public static final String MOD_MENU_ID = "modmenu";

  private final BooleanSupplier wanted;
  private final BooleanSupplier modMenuPresent;
  private final Runnable shown;

  public SettingsHint(
      final BooleanSupplier wanted, final BooleanSupplier modMenuPresent, final Runnable shown) {
    this.wanted = wanted;
    this.modMenuPresent = modMenuPresent;
    this.shown = shown;
  }

  public static void register() {
    final SettingsHint hint =
        new SettingsHint(
            () -> ClientSettings.value(PlayerSettings.SHOW_SETTINGS_HINT),
            () -> FabricLoader.getInstance().isModLoaded(MOD_MENU_ID),
            () -> ClientSettings.set(PlayerSettings.SHOW_SETTINGS_HINT, false));
    ClientPlayConnectionEvents.JOIN.register(
        (handler, sender, client) -> hint.offer(client.inGameHud.getChatHud()::addMessage));
  }

  public void offer(final Consumer<Text> chat) {
    if (wanted.getAsBoolean() && modMenuPresent.getAsBoolean()) {
      chat.accept(Text.translatable(MESSAGE_KEY));
      shown.run();
    }
  }
}
