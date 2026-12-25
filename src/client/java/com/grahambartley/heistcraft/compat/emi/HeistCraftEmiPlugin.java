package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.compat.AlarmLockExamples;
import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.DoorDyeingExamples;
import com.grahambartley.heistcraft.compat.ExampleStacks;
import com.grahambartley.heistcraft.compat.GunsmithingSource;
import com.grahambartley.heistcraft.compat.KeyCopyingExamples;
import com.grahambartley.heistcraft.compat.MinecraftExampleStacks;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.compat.ShippedItemInfo;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

public final class HeistCraftEmiPlugin implements EmiPlugin {

  public static final Identifier CATEGORY_ID = Identifier.of(HeistCraft.MOD_ID, "gunsmithing");

  private final Supplier<List<RegisteredDoor>> doors;
  private final Supplier<List<RecipeViewerInfo>> accessories;
  private final Function<DyeColor, DyeItem> dyes;
  private final ExampleStacks stacks;
  private final EmiRecipeBuilder recipes;
  private final Supplier<List<CraftingExample>> alarmLocks;
  private final GunsmithingSource gunsmithing;

  public HeistCraftEmiPlugin() {
    this(
        ModDoors::doors,
        ShippedItemInfo::all,
        DyeItem::byColor,
        new MinecraftExampleStacks(),
        new StandardEmiRecipeBuilder(),
        () -> AlarmLockExamples.forEveryMetal(new MinecraftExampleStacks()),
        GunsmithingSource.shipped());
  }

  HeistCraftEmiPlugin(
      final Supplier<List<RegisteredDoor>> doors,
      final Supplier<List<RecipeViewerInfo>> accessories,
      final Function<DyeColor, DyeItem> dyes,
      final ExampleStacks stacks,
      final EmiRecipeBuilder recipes,
      final Supplier<List<CraftingExample>> alarmLocks,
      final GunsmithingSource gunsmithing) {
    this.alarmLocks = alarmLocks;
    this.gunsmithing = gunsmithing;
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
    for (final RecipeViewerInfo info : gunsmithing.shown(accessories.get())) {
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
    registerGunsmithing(registry);
  }

  private void registerGunsmithing(final EmiRegistry registry) {
    final Set<Item> hidden = gunsmithing.hidden().get();
    if (!hidden.isEmpty()) {
      registry.removeEmiStacks(
          stack -> stack.getKey() instanceof Item item && hidden.contains(item));
    }
    final List<GunsmithingDisplay> displays = gunsmithing.displays().get();
    if (displays.isEmpty()) {
      return;
    }
    final Item bench = gunsmithing.bench().get();
    final EmiRecipeCategory category = recipes.category(CATEGORY_ID, bench);
    registry.addCategory(category);
    registry.addWorkstation(category, recipes.workstation(bench));
    for (final GunsmithingDisplay display : displays) {
      registry.addRecipe(recipes.gunsmithing(category, display));
    }
  }
}
