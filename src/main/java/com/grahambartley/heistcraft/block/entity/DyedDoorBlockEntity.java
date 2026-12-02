package com.grahambartley.heistcraft.block.entity;

import com.grahambartley.heistcraft.dye.DoorDye;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class DyedDoorBlockEntity extends BlockEntity implements DyedCell {

  private final DyeSlot slot = new DyeSlot();

  public DyedDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.dyedDoor(), pos, state);
  }

  @Override
  public DoorDye dye() {
    return slot.dye();
  }

  @Override
  public void setDye(final DoorDye newDye) {
    if (!slot.set(newDye)) {
      return;
    }
    markDirty();
    if (world != null) {
      world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }
  }

  @Override
  public Object getRenderData() {
    return slot.dye();
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    slot.write(nbt);
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    if (slot.read(nbt) && world != null && world.isClient()) {
      world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
    }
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
