package com.grahambartley.heistcraft.block.entity;

import com.grahambartley.heistcraft.dye.DoorDye;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class DyedSlidingDoorBlockEntity extends SlidingDoorBlockEntity implements DyedCell {

  private final DyeSlot slot = new DyeSlot();

  public DyedSlidingDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.dyedSlidingDoor(), pos, state);
  }

  @Override
  public DoorDye dye() {
    return slot.dye();
  }

  @Override
  public void setDye(final DoorDye newDye) {
    if (slot.set(newDye)) {
      publish();
    }
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    slot.write(nbt);
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    slot.read(nbt);
  }
}
