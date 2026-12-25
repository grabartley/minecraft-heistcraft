package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.gunsmith.GunSettings;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;

public record GunsmithingSource(Supplier<Item> bench, Supplier<List<GunsmithingDisplay>> displays) {

  public static GunsmithingSource shipped() {
    return new GunsmithingSource(Gunsmithing::benchItem, GunsmithingSource::loaded);
  }

  private static List<GunsmithingDisplay> loaded() {
    final MinecraftClient client = MinecraftClient.getInstance();
    return client.world == null
        ? List.of()
        : GunsmithingDisplay.all(client.world.getRecipeManager(), GunSettings.in(client.world));
  }
}
