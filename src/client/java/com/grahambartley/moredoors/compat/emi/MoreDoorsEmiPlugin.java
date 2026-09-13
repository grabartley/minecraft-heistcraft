package com.grahambartley.moredoors.compat.emi;

import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import java.util.function.Supplier;

public final class MoreDoorsEmiPlugin implements EmiPlugin {

  private final Supplier<List<RegisteredDoor>> doors;

  public MoreDoorsEmiPlugin() {
    this(ModDoors::doors);
  }

  MoreDoorsEmiPlugin(final Supplier<List<RegisteredDoor>> doors) {
    this.doors = doors;
  }

  @Override
  public void register(final EmiRegistry registry) {
    for (final RecipeViewerInfo info : RecipeViewerInfo.forDoors(doors.get())) {
      registry.addRecipe(
          new EmiInfoRecipe(List.of(EmiStack.of(info.item())), info.lines(), info.id()));
    }
  }
}
