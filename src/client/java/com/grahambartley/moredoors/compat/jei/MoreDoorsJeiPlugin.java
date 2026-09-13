package com.grahambartley.moredoors.compat.jei;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.function.Supplier;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@JeiPlugin
public final class MoreDoorsJeiPlugin implements IModPlugin {

  private static final Identifier PLUGIN_ID = Identifier.of(MoreDoors.MOD_ID, "jei_plugin");

  private final Supplier<List<RegisteredDoor>> doors;

  public MoreDoorsJeiPlugin() {
    this(ModDoors::doors);
  }

  MoreDoorsJeiPlugin(final Supplier<List<RegisteredDoor>> doors) {
    this.doors = doors;
  }

  @Override
  public Identifier getPluginUid() {
    return PLUGIN_ID;
  }

  @Override
  public void registerRecipes(final IRecipeRegistration registration) {
    for (final RecipeViewerInfo info : RecipeViewerInfo.forDoors(doors.get())) {
      registration.addIngredientInfo(info.item(), info.lines().toArray(Text[]::new));
    }
  }
}
