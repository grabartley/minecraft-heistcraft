package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithTab;
import net.minecraft.util.Identifier;

public final class GunsmithTextures {

  private GunsmithTextures() {}

  public static Identifier background(final GunsmithTab tab) {
    return GunsmithScreen.id("textures/gui/gunsmith_bench/" + tab.id() + ".png");
  }

  public static Identifier tab(final int column, final boolean selected) {
    return Identifier.ofVanilla(
        "container/creative_inventory/tab_top_"
            + (selected ? "selected_" : "unselected_")
            + (column + 1));
  }
}
