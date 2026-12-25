package com.grahambartley.heistcraft.compat.jei;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.compat.AlarmLockExamples;
import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.DoorDyeingExamples;
import com.grahambartley.heistcraft.compat.ExampleStacks;
import com.grahambartley.heistcraft.compat.GunsmithingSource;
import com.grahambartley.heistcraft.compat.MinecraftExampleStacks;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.compat.ShippedItemInfo;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

@JeiPlugin
public final class HeistCraftJeiPlugin implements IModPlugin {

  private static final Identifier PLUGIN_ID = Identifier.of(HeistCraft.MOD_ID, "jei_plugin");

  private final Supplier<List<RegisteredDoor>> doors;
  private final Supplier<List<RecipeViewerInfo>> accessories;
  private final Function<DyeColor, DyeItem> dyes;
  private final ExampleStacks stacks;
  private final Supplier<List<CraftingExample>> alarmLocks;
  private final GunsmithingSource gunsmithing;

  public HeistCraftJeiPlugin() {
    this(
        ModDoors::doors,
        ShippedItemInfo::all,
        DyeItem::byColor,
        new MinecraftExampleStacks(),
        () -> AlarmLockExamples.forEveryMetal(new MinecraftExampleStacks()),
        GunsmithingSource.shipped());
  }

  HeistCraftJeiPlugin(
      final Supplier<List<RegisteredDoor>> doors,
      final Supplier<List<RecipeViewerInfo>> accessories,
      final Function<DyeColor, DyeItem> dyes,
      final ExampleStacks stacks,
      final Supplier<List<CraftingExample>> alarmLocks,
      final GunsmithingSource gunsmithing) {
    this.alarmLocks = alarmLocks;
    this.gunsmithing = gunsmithing;
    this.doors = doors;
    this.accessories = accessories;
    this.dyes = dyes;
    this.stacks = stacks;
  }

  @Override
  public Identifier getPluginUid() {
    return PLUGIN_ID;
  }

  @Override
  public void registerCategories(final IRecipeCategoryRegistration registration) {
    registration.addRecipeCategories(
        new GunsmithingJeiCategory(
            registration.getJeiHelpers().getGuiHelper(), gunsmithing.bench().get()));
  }

  @Override
  public void registerRecipeCatalysts(final IRecipeCatalystRegistration registration) {
    registration.addRecipeCatalyst(gunsmithing.bench().get(), GunsmithingJeiCategory.TYPE);
  }

  @Override
  public void registerVanillaCategoryExtensions(
      final IVanillaCategoryExtensionRegistration registration) {
    registration
        .getCraftingCategory()
        .addExtension(KeyCopyingRecipe.class, new KeyCopyingJeiExtension(stacks));
  }

  @Override
  public void registerRecipes(final IRecipeRegistration registration) {
    final List<RegisteredDoor> registered = doors.get();
    for (final RecipeViewerInfo info : RecipeViewerInfo.forDoors(registered)) {
      registration.addIngredientInfo(info.item(), info.lines().toArray(Text[]::new));
    }
    for (final RecipeViewerInfo info : gunsmithing.shown(accessories.get())) {
      registration.addIngredientInfo(info.item(), info.lines().toArray(Text[]::new));
    }
    final List<RecipeEntry<CraftingRecipe>> examples =
        Stream.concat(
                DoorDyeingExamples.forDoors(registered, dyes, stacks).stream(),
                alarmLocks.get().stream())
            .map(JeiShapelessExamples::of)
            .toList();
    if (!examples.isEmpty()) {
      registration.addRecipes(RecipeTypes.CRAFTING, examples);
    }
    final List<GunsmithingDisplay> displays = gunsmithing.displays().get();
    if (!displays.isEmpty()) {
      registration.addRecipes(GunsmithingJeiCategory.TYPE, displays);
    }
  }

  @Override
  public void onRuntimeAvailable(final IJeiRuntime runtime) {
    final List<ItemStack> hidden = gunsmithing.hidden().get().stream().map(stacks::of).toList();
    if (!hidden.isEmpty()) {
      runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hidden);
    }
  }
}
