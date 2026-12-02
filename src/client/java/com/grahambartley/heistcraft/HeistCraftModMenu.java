package com.grahambartley.heistcraft;

import com.grahambartley.heistcraft.client.gui.config.HeistCraftConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class HeistCraftModMenu implements ModMenuApi {

  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return HeistCraftConfigScreen::create;
  }
}
