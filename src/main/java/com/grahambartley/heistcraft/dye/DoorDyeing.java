package com.grahambartley.heistcraft.dye;

import com.grahambartley.heistcraft.item.DyedDoorItem;
import java.util.List;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;

public record DoorDyeing(ItemStack door, DyeItem dye) {

  public static final int INGREDIENTS = 2;

  public static Optional<DoorDyeing> of(final List<ItemStack> stacks) {
    ItemStack door = ItemStack.EMPTY;
    DyeItem dye = null;
    for (final ItemStack stack : stacks) {
      if (stack.isEmpty()) {
        continue;
      }
      if (stack.getItem() instanceof DyedDoorItem && door.isEmpty()) {
        door = stack;
      } else if (stack.getItem() instanceof DyeItem found && dye == null) {
        dye = found;
      } else {
        return Optional.empty();
      }
    }
    return door.isEmpty() || dye == null
        ? Optional.empty()
        : Optional.of(new DoorDyeing(door, dye));
  }

  public ItemStack result() {
    final ItemStack dyed = door.copyWithCount(1);
    dyed.set(DataComponentTypes.BASE_COLOR, dye.getColor());
    return dyed;
  }
}
