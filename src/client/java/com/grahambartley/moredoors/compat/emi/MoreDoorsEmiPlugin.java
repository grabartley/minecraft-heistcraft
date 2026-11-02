package com.grahambartley.moredoors.compat.emi;

import com.grahambartley.moredoors.compat.AccessoryInfo;
import com.grahambartley.moredoors.compat.AccessoryItems;
import com.grahambartley.moredoors.compat.AlarmLockExamples;
import com.grahambartley.moredoors.compat.CraftingExample;
import com.grahambartley.moredoors.compat.DoorDyeingExamples;
import com.grahambartley.moredoors.compat.ExampleStacks;
import com.grahambartley.moredoors.compat.FenceInfo;
import com.grahambartley.moredoors.compat.HatchInfo;
import com.grahambartley.moredoors.compat.KeyCopyingExamples;
import com.grahambartley.moredoors.compat.MinecraftExampleStacks;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.compat.VaultDecorInfo;
import com.grahambartley.moredoors.compat.VaultItemInfo;
import com.grahambartley.moredoors.compat.VaultKitInfo;
import com.grahambartley.moredoors.hatch.ModHatches;
import com.grahambartley.moredoors.lock.KeyCopyingRecipe;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.item.DyeItem;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.util.DyeColor;

public final class MoreDoorsEmiPlugin implements EmiPlugin {

  private final Supplier<List<RegisteredDoor>> doors;
  private final Supplier<List<RecipeViewerInfo>> accessories;
  private final Function<DyeColor, DyeItem> dyes;
  private final ExampleStacks stacks;
  private final EmiRecipeBuilder recipes;
  private final Supplier<List<CraftingExample>> alarmLocks;

  public MoreDoorsEmiPlugin() {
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
        new StandardEmiRecipeBuilder(),
        () -> AlarmLockExamples.forEveryMetal(new MinecraftExampleStacks()));
  }

  MoreDoorsEmiPlugin(
      final Supplier<List<RegisteredDoor>> doors,
      final Supplier<List<RecipeViewerInfo>> accessories,
      final Function<DyeColor, DyeItem> dyes,
      final ExampleStacks stacks,
      final EmiRecipeBuilder recipes,
      final Supplier<List<CraftingExample>> alarmLocks) {
    this.alarmLocks = alarmLocks;
    this.doors = doors;
    this.accessories = accessories;
    this.dyes = dyes;
    this.stacks = stacks;
    this.recipes = recipes;
  }

  @Override
  public void register(final EmiRegistry registry) {
    final List<RegisteredDoor> registered = doors.get();
    for (final RecipeViewerInfo info : RecipeViewerInfo.forDoors(registered)) {
      registry.addRecipe(recipes.info(info));
    }
    for (final RecipeViewerInfo info : accessories.get()) {
      registry.addRecipe(recipes.info(info));
    }
    for (final CraftingExample example : DoorDyeingExamples.forDoors(registered, dyes, stacks)) {
      registry.addRecipe(recipes.crafting(example));
    }
    for (final CraftingExample example : alarmLocks.get()) {
      registry.addRecipe(recipes.crafting(example));
    }
    for (final RecipeEntry<CraftingRecipe> entry :
        registry.getRecipeManager().listAllOfType(RecipeType.CRAFTING)) {
      if (entry.value() instanceof KeyCopyingRecipe recipe) {
        registry.removeRecipes(entry.id());
        registry.addRecipe(
            recipes.crafting(KeyCopyingExamples.forRecipe(entry.id(), recipe, stacks)));
      }
    }
  }
}
