package com.grahambartley.heistcraft;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.shared.awareness.api.AwarenessConfig;
import com.grahambartley.shared.config.client.api.ConfigScreens;
import com.grahambartley.shared.gore.client.api.GoreConfig;
import com.grahambartley.shared.guns.api.GunsConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class HeistCraftModMenu implements ModMenuApi {

  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return parent ->
        ConfigScreens.create(
            HeistCraftConfig.SPEC, parent, GunsConfig.SPEC, AwarenessConfig.SPEC, GoreConfig.SPEC);
  }
}
