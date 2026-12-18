package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.List;
import java.util.Optional;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

public class HeistMaskRecipe extends SpecialCraftingRecipe {

  public static final int LEATHER_NEEDED = 3;
  private static final int SLOTS_NEEDED = LEATHER_NEEDED + 1;

  public HeistMaskRecipe(final CraftingRecipeCategory category) {
    super(category);
  }

  @Override
  public boolean matches(final CraftingRecipeInput input, final World world) {
    return dyeIn(input).isPresent();
  }

  @Override
  public ItemStack craft(
      final CraftingRecipeInput input, final RegistryWrapper.WrapperLookup lookup) {
    return dyeIn(input).map(HeistMaskRecipe::maskDyed).orElse(ItemStack.EMPTY);
  }

  public static ItemStack maskDyed(final DyeItem dye) {
    return DyedColorComponent.setColor(new ItemStack(HeistGear.heistMask()), List.of(dye));
  }

  @Override
  public boolean fits(final int width, final int height) {
    return width * height >= SLOTS_NEEDED;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return HeistGear.heistMaskRecipe();
  }

  private static Optional<DyeItem> dyeIn(final CraftingRecipeInput input) {
    int leather = 0;
    DyeItem dye = null;
    for (final ItemStack stack : input.getStacks()) {
      if (stack.isEmpty()) {
        continue;
      }
      if (stack.isOf(Items.LEATHER)) {
        leather++;
      } else if (stack.getItem() instanceof DyeItem item && dye == null) {
        dye = item;
      } else {
        return Optional.empty();
      }
    }
    return leather == LEATHER_NEEDED ? Optional.ofNullable(dye) : Optional.empty();
  }
}
