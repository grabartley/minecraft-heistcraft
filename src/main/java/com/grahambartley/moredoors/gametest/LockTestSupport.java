package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.KeyringContents;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.CraftingRecipeInput;

public final class LockTestSupport {

  public static final UUID FIRST = UUID.fromString("11111111-2222-3333-4444-555555555555");
  public static final UUID SECOND = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  private LockTestSupport() {}

  public static ItemStack lock(final LockMetal metal, final UUID id) {
    final ItemStack stack = new ItemStack(LockItems.lock(metal));
    LockIdentity.stamp(stack, id);
    return stack;
  }

  public static ItemStack key(final LockMetal metal, final UUID id) {
    final ItemStack stack = new ItemStack(LockItems.key(metal));
    LockIdentity.stamp(stack, id);
    return stack;
  }

  public static ItemStack keyring(final ItemStack... keys) {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    KeyringContents contents = KeyringContents.EMPTY;
    for (final ItemStack key : keys) {
      contents = contents.with(key);
    }
    contents.applyTo(ring);
    return ring;
  }

  public static CraftingRecipeInput grid(final ItemStack... stacks) {
    return CraftingRecipeInput.create(stacks.length, 1, List.of(stacks));
  }
}
