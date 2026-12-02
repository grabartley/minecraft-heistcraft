package com.grahambartley.heistcraft.client.config;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

public final class SettingsHint {

  public static final String MESSAGE_KEY = "heistcraft.config.settings_hint";
  public static final String MOD_MENU_ID = "modmenu";

  private final ClientStateManager state;
  private final BooleanSupplier modMenuPresent;

  public SettingsHint(final ClientStateManager state, final BooleanSupplier modMenuPresent) {
    this.state = state;
    this.modMenuPresent = modMenuPresent;
  }

  public static void register(final ClientStateManager state) {
    final SettingsHint hint =
        new SettingsHint(state, () -> FabricLoader.getInstance().isModLoaded(MOD_MENU_ID));
    ClientPlayConnectionEvents.JOIN.register(
        (handler, sender, client) -> hint.offer(client.inGameHud.getChatHud()::addMessage));
  }

  public boolean offer(final Consumer<Text> chat) {
    if (state.get().configScreenHintShown() || !modMenuPresent.getAsBoolean()) {
      return false;
    }
    chat.accept(Text.translatable(MESSAGE_KEY));
    state.update(current -> current.withConfigScreenHintShown(true));
    return true;
  }
}
