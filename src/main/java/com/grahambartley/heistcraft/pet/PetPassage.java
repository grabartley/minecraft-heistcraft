package com.grahambartley.heistcraft.pet;

import com.grahambartley.heistcraft.block.PetDoorBlock;
import com.grahambartley.heistcraft.door.DoorOperationGates;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class PetPassage {

  public static final float LARGEST_PET = 1.0f;

  private PetPassage() {}

  public static boolean isShutDoorFlap(final BlockState state) {
    return state.getBlock() instanceof PetDoorBlock
        && state.get(PetDoorBlock.FLAP).isFlap()
        && !state.get(DoorBlock.OPEN);
  }

  public static boolean fits(final float width, final float height) {
    return width <= LARGEST_PET && height <= LARGEST_PET;
  }

  public static boolean isTamedPet(final Entity entity) {
    if (entity instanceof TameableEntity pet) {
      return pet.isTamed();
    }
    return entity instanceof Tameable pet && pet.getOwnerUuid() != null;
  }

  public static boolean passes(final BlockState state, final Entity entity, final BlockPos pos) {
    return isShutDoorFlap(state)
        && isTamedPet(entity)
        && fits(entity.getWidth(), entity.getHeight())
        && entity.getWorld() instanceof ServerWorld world
        && DoorOperationGates.shared().allowsOpening(world, pos);
  }
}
