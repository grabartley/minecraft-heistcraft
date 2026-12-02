package com.grahambartley.heistcraft.dye;

import com.grahambartley.heistcraft.block.entity.DyedCell;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class DoorPainting {

  private DoorPainting() {}

  public static DoorDye dyeAt(final BlockView world, final BlockPos pos) {
    return world.getBlockEntity(pos) instanceof DyedCell cell ? cell.dye() : DoorDye.UNDYED;
  }

  public static DoorDye dyeOf(final ItemStack stack) {
    return DoorDye.of(stack.get(DataComponentTypes.BASE_COLOR));
  }

  public static void paint(
      final ServerWorld world, final DoorStructure structure, final DoorDye dye) {
    for (final BlockPos pos : structure.reservedPositions()) {
      if (world.getBlockEntity(pos) instanceof DyedCell cell) {
        cell.setDye(dye);
      }
    }
  }

  public static ItemStack withDyeAt(
      final ItemStack stack, final BlockView world, final BlockPos pos) {
    dyeAt(world, pos).color().ifPresent(color -> stack.set(DataComponentTypes.BASE_COLOR, color));
    return stack;
  }
}
