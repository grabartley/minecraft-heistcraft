package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.util.Identifier;

public final class GunsmithingEmiRecipe implements EmiRecipe {

  public static final int NOTE_COLOUR = 0x404040;
  private static final int LARGE_SLOT_OFFSET = 4;

  private final EmiRecipeCategory category;
  private final GunsmithingDisplay display;

  public GunsmithingEmiRecipe(final EmiRecipeCategory category, final GunsmithingDisplay display) {
    this.category = category;
    this.display = display;
  }

  @Override
  public EmiRecipeCategory getCategory() {
    return category;
  }

  @Override
  public Identifier getId() {
    return display.id();
  }

  @Override
  public List<EmiIngredient> getInputs() {
    return display.inputs().stream().map(GunsmithingEmiRecipe::ingredient).toList();
  }

  @Override
  public List<EmiStack> getOutputs() {
    return List.of(EmiStack.of(display.output()));
  }

  @Override
  public int getDisplayWidth() {
    return GunsmithingDisplay.WIDTH;
  }

  @Override
  public int getDisplayHeight() {
    return GunsmithingDisplay.HEIGHT;
  }

  @Override
  public void addWidgets(final WidgetHolder widgets) {
    for (final GunsmithingDisplay.Input input : display.inputs()) {
      widgets.addSlot(ingredient(input), input.x(), input.y());
    }
    widgets.addTexture(
        EmiTexture.EMPTY_ARROW, GunsmithingDisplay.ARROW_X, GunsmithingDisplay.ARROW_Y);
    widgets
        .addSlot(
            EmiStack.of(display.output()),
            GunsmithingDisplay.OUTPUT_X - LARGE_SLOT_OFFSET,
            GunsmithingDisplay.OUTPUT_Y - LARGE_SLOT_OFFSET)
        .large(true)
        .recipeContext(this);
    display
        .note()
        .ifPresent(note -> widgets.addText(note, 0, GunsmithingDisplay.NOTE_Y, NOTE_COLOUR, false));
  }

  private static EmiIngredient ingredient(final GunsmithingDisplay.Input input) {
    return EmiIngredient.of(input.stacks().stream().map(EmiStack::of).toList());
  }
}
