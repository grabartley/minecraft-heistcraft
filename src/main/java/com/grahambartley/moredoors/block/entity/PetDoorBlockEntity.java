package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.structure.SidedMotion;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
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
    SidedMotion.CODEC
        .encodeStart(NbtOps.INSTANCE, flap)
        .result()
        .ifPresent(encoded -> nbt.put(FLAP_KEY, encoded));
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    flap =
        SidedMotion.CODEC
            .parse(NbtOps.INSTANCE, nbt.get(FLAP_KEY))
            .result()
            .orElse(SidedMotion.SHUT);
  }
}
