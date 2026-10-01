package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.dye.DoorDye;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class DyedDoorBlockEntity extends BlockEntity {

  public static final String DYE_KEY = "dye";

  private DoorDye dye = DoorDye.UNDYED;

  public DyedDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.dyedDoor(), pos, state);
  }

  public DoorDye dye() {
    return dye;
  }

  public void setDye(final DoorDye newDye) {
    if (dye == newDye) {
      return;
    }
    dye = newDye;
    markDirty();
    if (world != null) {
      world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }
  }

  @Override
  public Object getRenderData() {
    return dye;
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    nbt.putString(DYE_KEY, dye.asString());
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    final DoorDye read = DoorDye.named(nbt.getString(DYE_KEY));
    final boolean changed = read != dye;
    dye = read;
    if (changed && world != null && world.isClient()) {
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
