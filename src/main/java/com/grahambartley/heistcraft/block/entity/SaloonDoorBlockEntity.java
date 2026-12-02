package com.grahambartley.heistcraft.block.entity;

import com.grahambartley.heistcraft.animation.MotionClips;
import com.grahambartley.heistcraft.block.SaloonHinge;
import com.grahambartley.heistcraft.block.SaloonSwing;
import com.grahambartley.heistcraft.structure.SidedMotion;
import com.grahambartley.heistcraft.structure.SlideMotion;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class SaloonDoorBlockEntity extends BlockEntity {

  static final String SWING_KEY = "swing";

  private SidedMotion swing = SidedMotion.SHUT;
  private boolean known;

  public SaloonDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.saloonDoor(), pos, state);
  }

  public void swingTo(final SaloonSwing target, final long tick) {
    known = true;
    swing =
        swing.toward(
            target.isOpen(),
            target == SaloonSwing.FORWARD,
            tick,
            MotionClips.of(getCachedState().getBlock()));
    publish();
  }

  public void adoptResting(final SaloonSwing resting) {
    if (known) {
      return;
    }
    known = true;
    swing = new SidedMotion(SlideMotion.resting(resting.isOpen()), resting != SaloonSwing.BACK);
    publish();
  }

  private void publish() {
    markDirty();
    if (world != null) {
      world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }
  }

  public float degreesAt(final double tick) {
    return (float) swing.signedAmountAt(MotionClips.of(getCachedState().getBlock()), tick)
        * SaloonHinge.forwardSign(getCachedState().get(DoorBlock.HINGE));
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    swing.writeTo(nbt, SWING_KEY);
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    swing = SidedMotion.readFrom(nbt, SWING_KEY);
    known = nbt.contains(SWING_KEY);
  }

  @Override
  public Packet<ClientPlayPacketListener> toUpdatePacket() {
    return BlockEntityUpdateS2CPacket.create(this);
  }

  @Override
  public NbtCompound toInitialChunkDataNbt(final RegistryWrapper.WrapperLookup registries) {
    return createNbt(registries);
  }
}
