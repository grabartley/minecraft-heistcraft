package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.block.SaloonHinge;
import com.grahambartley.moredoors.block.SaloonSwing;
import com.grahambartley.moredoors.structure.SidedMotion;
import com.grahambartley.moredoors.structure.SlideMotion;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class SaloonDoorBlockEntity extends BlockEntity {

  static final String SWING_KEY = "swing";

  private SidedMotion swing = SidedMotion.SHUT;

  public SaloonDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.saloonDoor(), pos, state);
  }

  public void swingTo(final SaloonSwing target, final long tick) {
    swing =
        swing.toward(
            target.isOpen(),
            target == SaloonSwing.FORWARD,
            tick,
            MotionClips.of(getCachedState().getBlock()));
    publish();
  }

  public void restAt(final SaloonSwing resting) {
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
    SidedMotion.CODEC
        .encodeStart(NbtOps.INSTANCE, swing)
        .result()
        .ifPresent(encoded -> nbt.put(SWING_KEY, encoded));
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    swing =
        SidedMotion.CODEC
            .parse(NbtOps.INSTANCE, nbt.get(SWING_KEY))
            .result()
            .orElse(SidedMotion.SHUT);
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
