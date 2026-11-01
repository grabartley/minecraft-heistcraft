package com.grahambartley.moredoors.compat.jei;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.compat.AccessoryInfo;
import com.grahambartley.moredoors.compat.AccessoryItems;
import com.grahambartley.moredoors.compat.AlarmLockExamples;
import com.grahambartley.moredoors.compat.CraftingExample;
import com.grahambartley.moredoors.compat.DoorDyeingExamples;
import com.grahambartley.moredoors.compat.ExampleStacks;
import com.grahambartley.moredoors.compat.FenceInfo;
import com.grahambartley.moredoors.compat.HatchInfo;
import com.grahambartley.moredoors.compat.MinecraftExampleStacks;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.compat.VaultDecorInfo;
import com.grahambartley.moredoors.compat.VaultItemInfo;
import com.grahambartley.moredoors.compat.VaultKitInfo;
import com.grahambartley.moredoors.hatch.ModHatches;
import com.grahambartley.moredoors.lock.KeyCopyingRecipe;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.item.DyeItem;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

@JeiPlugin
public final class MoreDoorsJeiPlugin implements IModPlugin {

  private static final Identifier PLUGIN_ID = Identifier.of(MoreDoors.MOD_ID, "jei_plugin");

  private final Supplier<List<RegisteredDoor>> doors;
  private final Supplier<List<RecipeViewerInfo>> accessories;
  private final Function<DyeColor, DyeItem> dyes;
  private final ExampleStacks stacks;
  private final Supplier<List<CraftingExample>> alarmLocks;

  public MoreDoorsJeiPlugin() {
    this(
        ModDoors::doors,
        () ->
            Stream.of(
                    AccessoryInfo.forShippedItems(AccessoryItems.shipped()),
                    HatchInfo.forHatches(ModHatches.hatches()),
                    VaultItemInfo.forShippedItems(),
                    VaultKitInfo.forShippedItems(),
                    VaultDecorInfo.forShippedItems(),
                    FenceInfo.forShippedItems())
                .flatMap(List::stream)
                .toList(),
        DyeItem::byColor,
        new MinecraftExampleStacks(),
        () -> AlarmLockExamples.forEveryMetal(new MinecraftExampleStacks()));
  }

  MoreDoorsJeiPlugin(
      final Supplier<List<RegisteredDoor>> doors,
      final Supplier<List<RecipeViewerInfo>> accessories,
      final Function<DyeColor, DyeItem> dyes,
      final ExampleStacks stacks,
      final Supplier<List<CraftingExample>> alarmLocks) {
    this.alarmLocks = alarmLocks;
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
    for (final RecipeViewerInfo info : accessories.get()) {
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
  }
}
