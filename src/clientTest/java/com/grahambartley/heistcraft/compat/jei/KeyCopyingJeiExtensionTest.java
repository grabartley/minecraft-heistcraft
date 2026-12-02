package com.grahambartley.heistcraft.compat.jei;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.KeyCopyingExamples;
import com.grahambartley.heistcraft.compat.RecordingExampleStacks;
import com.grahambartley.heistcraft.compat.TestLocks;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyCopyingJeiExtensionTest {

  @Test
  @DisplayName("the grid shows the shared example shapeless, original and metal in, copy out")
  void drawsTheSharedExampleShapeless() {
    TestLocks.registerUnbound();
    final RecordingExampleStacks stacks = new RecordingExampleStacks();
    final RecipeEntry<KeyCopyingRecipe> recipe =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "copper_key_copy"), TestLocks.copying(LockMetal.COPPER));
    final IRecipeLayoutBuilder builder = mock(IRecipeLayoutBuilder.class);
    final ICraftingGridHelper grid = mock(ICraftingGridHelper.class);
    final CraftingExample expected =
        KeyCopyingExamples.forRecipe(recipe.id(), recipe.value(), stacks);

    new KeyCopyingJeiExtension(stacks).setRecipe(recipe, builder, grid, mock(IFocusGroup.class));

    verify(grid).createAndSetInputs(builder, expected.inputs(), 0, 0);
    verify(grid).createAndSetOutputs(builder, List.of(expected.output()));
  }
}
