package com.grahambartley.moredoors.compat.jei;

import com.grahambartley.moredoors.MoreDoors;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import net.minecraft.util.Identifier;

@JeiPlugin
public final class MoreDoorsJeiPlugin implements IModPlugin {

  private static final Identifier PLUGIN_ID = Identifier.of(MoreDoors.MOD_ID, "jei_plugin");

  @Override
  public Identifier getPluginUid() {
    return PLUGIN_ID;
  }
}
