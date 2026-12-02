package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.compat.AlarmLockExamples;
import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.DoorDyeingExamples;
import com.grahambartley.heistcraft.compat.ExampleStacks;
import com.grahambartley.heistcraft.compat.KeyCopyingExamples;
import com.grahambartley.heistcraft.compat.MinecraftExampleStacks;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.compat.ShippedItemInfo;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.item.DyeItem;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.util.DyeColor;

public final class HeistCraftEmiPlugin implements EmiPlugin {

  private final Supplier<List<RegisteredDoor>> doors;
  private final Supplier<List<RecipeViewerInfo>> accessories;
  private final Function<DyeColor, DyeItem> dyes;
  private final ExampleStacks stacks;
  private final EmiRecipeBuilder recipes;
  private final Supplier<List<CraftingExample>> alarmLocks;

  public HeistCraftEmiPlugin() {
    this(
        ModDoors::doors,
        ShippedItemInfo::all,
        DyeItem::byColor,
        new MinecraftExampleStacks(),
        new StandardEmiRecipeBuilder(),
        () -> AlarmLockExamples.forEveryMetal(new MinecraftExampleStacks()));
  }

  HeistCraftEmiPlugin(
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
