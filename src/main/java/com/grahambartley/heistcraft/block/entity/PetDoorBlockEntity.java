package com.grahambartley.heistcraft.block.entity;

import com.grahambartley.heistcraft.animation.MotionClips;
import com.grahambartley.heistcraft.structure.SidedMotion;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class PetDoorBlockEntity extends AnimatedLeafBlockEntity {

  public static final String FLAP_CLIP = "pet_door_flap";

  static final String FLAP_KEY = "flap";

  private SidedMotion flap = SidedMotion.SHUT;

  public PetDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.petDoor(), pos, state);
  }

  public void swingFlap(final boolean open, final boolean forward, final long tick) {
    flap = flap.toward(open, forward, tick, MotionClips.named(FLAP_CLIP));
    publish();
  }

  public double flapDegreesAt(final double tick) {
    return flap.signedAmountAt(MotionClips.named(FLAP_CLIP), tick);
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    flap.writeTo(nbt, FLAP_KEY);
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    flap = SidedMotion.readFrom(nbt, FLAP_KEY);
  }
}
