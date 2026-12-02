package com.grahambartley.heistcraft.compat;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;

public final class RecordingExampleStacks implements ExampleStacks {

  private final Map<List<Object>, ItemStack> made = new HashMap<>();

  @Override
  public ItemStack of(final Item item) {
    return stackFor(List.of("of", item));
  }

  @Override
  public ItemStack dyed(final Item door, final DyeItem dye) {
    return stackFor(List.of("dyed", door, dye));
  }

  @Override
  public ItemStack cut(final LockMetal metal, final UUID lock) {
    return stackFor(List.of("cut", metal, lock));
  }

  @Override
  public ItemStack alarmed(final Item lock) {
    return stackFor(List.of("alarmed", lock));
  }

  @Override
  public List<ItemStack> matching(final Ingredient ingredient) {
    return List.of(stackFor(List.of("matching", ingredient)));
  }

  private ItemStack stackFor(final List<Object> request) {
    return made.computeIfAbsent(
        request,
        unused -> {
          final ItemStack stack = mock(ItemStack.class);
          when(stack.copy()).thenReturn(stack);
          return stack;
        });
  }
}
