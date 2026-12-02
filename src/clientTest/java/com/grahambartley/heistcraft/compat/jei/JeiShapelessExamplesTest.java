package com.grahambartley.heistcraft.compat.jei;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.compat.CraftingExample;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class JeiShapelessExamplesTest {

  private static final Identifier ID = Identifier.of("heistcraft", "/door_dyeing/dyed_door/red");

  @Test
  @DisplayName("an example becomes a shapeless recipe under its own id, one ingredient per slot")
  void becomesAShapelessRecipeUnderItsId() {
    final ItemStack output = stack();
    final CraftingExample example =
        new CraftingExample(ID, List.of(List.of(stack()), List.of(stack(), stack())), output);

    final RecipeEntry<CraftingRecipe> recipe = JeiShapelessExamples.of(example);

    assertEquals(ID, recipe.id());
    assertInstanceOf(ShapelessRecipe.class, recipe.value());
    assertEquals(2, recipe.value().getIngredients().size());
    assertEquals(2, recipe.value().getIngredients().get(1).getMatchingStacks().length);
    assertSame(output, recipe.value().getResult(null));
  }

  private static ItemStack stack() {
    final ItemStack stack = mock(ItemStack.class);
    when(stack.copy()).thenReturn(stack);
    return stack;
  }
}
