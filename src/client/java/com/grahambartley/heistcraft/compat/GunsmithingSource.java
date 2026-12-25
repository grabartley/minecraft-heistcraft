package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.gunsmith.GunSettings;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;

public record GunsmithingSource(
    Supplier<Item> bench, Supplier<List<GunsmithingDisplay>> displays, Supplier<Set<Item>> hidden) {

  public static GunsmithingSource shipped() {
    return new GunsmithingSource(
        Gunsmithing::benchItem, GunsmithingSource::loaded, GunsmithingSource::switchedOff);
  }

  public List<RecipeViewerInfo> shown(final List<RecipeViewerInfo> pages) {
    final Set<Item> off = hidden.get();
    return pages.stream().filter(page -> !off.contains(page.item())).toList();
  }

  private static List<GunsmithingDisplay> loaded() {
    final MinecraftClient client = MinecraftClient.getInstance();
    return client.world == null
        ? List.of()
        : GunsmithingDisplay.all(client.world.getRecipeManager(), GunSettings.in(client.world));
  }

  private static Set<Item> switchedOff() {
    final MinecraftClient client = MinecraftClient.getInstance();
    return client.world == null || GunSettings.in(client.world).gunsEnabled()
        ? Set.of()
        : Gunsmithing.forGuns();
  }
}
