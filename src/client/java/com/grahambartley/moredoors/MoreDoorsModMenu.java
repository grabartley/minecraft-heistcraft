package com.grahambartley.moredoors;

import com.grahambartley.moredoors.client.gui.config.MoreDoorsConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class MoreDoorsModMenu implements ModMenuApi {

  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return MoreDoorsConfigScreen::create;
  }
}
