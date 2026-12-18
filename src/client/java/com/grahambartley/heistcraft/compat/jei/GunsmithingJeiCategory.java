package com.grahambartley.heistcraft.compat.jei;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public final class GunsmithingJeiCategory implements IRecipeCategory<GunsmithingDisplay> {

  public static final RecipeType<GunsmithingDisplay> TYPE =
      RecipeType.create(HeistCraft.MOD_ID, "gunsmithing", GunsmithingDisplay.class);
  public static final String TITLE_KEY = "emi.category.heistcraft.gunsmithing";
  public static final int NOTE_COLOUR = 0x404040;
  private static final int SLOT_INSET = 1;

  private final IDrawable icon;
  private final IDrawableStatic arrow;

  public GunsmithingJeiCategory(final IGuiHelper guis, final Item bench) {
    this.icon = guis.createDrawableItemStack(new ItemStack(bench));
    this.arrow = guis.getRecipeArrow();
  }

  @Override
  public RecipeType<GunsmithingDisplay> getRecipeType() {
    return TYPE;
  }

  @Override
  public Text getTitle() {
    return Text.translatable(TITLE_KEY);
  }

  @Override
  public int getWidth() {
    return GunsmithingDisplay.WIDTH;
  }

  @Override
  public int getHeight() {
    return GunsmithingDisplay.HEIGHT;
  }

  @Override
  public IDrawable getIcon() {
    return icon;
  }

  @Override
  public void setRecipe(
      final IRecipeLayoutBuilder builder,
      final GunsmithingDisplay display,
      final IFocusGroup focuses) {
    for (final GunsmithingDisplay.Input input : display.inputs()) {
      builder
          .addSlot(RecipeIngredientRole.INPUT, input.x() + SLOT_INSET, input.y() + SLOT_INSET)
          .addItemStacks(input.stacks())
          .setStandardSlotBackground();
    }
    builder
        .addSlot(
            RecipeIngredientRole.OUTPUT,
            GunsmithingDisplay.OUTPUT_X + SLOT_INSET,
            GunsmithingDisplay.OUTPUT_Y + SLOT_INSET)
        .addItemStack(display.output())
        .setOutputSlotBackground();
  }

  @Override
  public void draw(
      final GunsmithingDisplay display,
      final IRecipeSlotsView slots,
      final DrawContext context,
      final double mouseX,
      final double mouseY) {
    arrow.draw(context, GunsmithingDisplay.ARROW_X, GunsmithingDisplay.ARROW_Y);
    display
        .note()
        .ifPresent(
            note ->
                context.drawText(
                    MinecraftClient.getInstance().textRenderer,
                    note,
                    0,
                    GunsmithingDisplay.NOTE_Y,
                    NOTE_COLOUR,
                    false));
  }
}
