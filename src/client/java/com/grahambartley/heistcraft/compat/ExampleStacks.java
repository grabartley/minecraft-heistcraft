package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;

public interface ExampleStacks {

  ItemStack of(Item item);

  ItemStack dyed(Item door, DyeItem dye);

  ItemStack cut(LockMetal metal, UUID lock);

  ItemStack alarmed(Item lock);

  List<ItemStack> matching(Ingredient ingredient);
}
