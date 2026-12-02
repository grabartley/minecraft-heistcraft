package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.dye.DoorDyeing;
import com.grahambartley.heistcraft.lock.LockAlarms;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.MatchingKey;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;

public final class MinecraftExampleStacks implements ExampleStacks {

  @Override
  public ItemStack of(final Item item) {
    return new ItemStack(item);
  }

  @Override
  public ItemStack dyed(final Item door, final DyeItem dye) {
    return new DoorDyeing(new ItemStack(door), dye).result();
  }

  @Override
  public ItemStack cut(final LockMetal metal, final UUID lock) {
    return MatchingKey.cut(metal, lock);
  }

  @Override
  public ItemStack alarmed(final Item lock) {
    final ItemStack stack = new ItemStack(lock);
    LockAlarms.fit(stack);
    return stack;
  }

  @Override
  public List<ItemStack> matching(final Ingredient ingredient) {
    return Arrays.asList(ingredient.getMatchingStacks());
  }
}
