package com.grahambartley.heistcraft.gate;

import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class GateLeverBlockEntity extends BlockEntity {

  static final String GATE_KEY = "gate";

  private BlockPos gate;
  private long swungAt;

  public GateLeverBlockEntity(final BlockPos pos, final BlockState state) {
    super(GateLevers.blockEntity(), pos, state);
  }

  public Optional<BlockPos> gate() {
    return Optional.ofNullable(gate);
  }

  public void link(final BlockPos linked) {
    gate = linked.toImmutable();
    markDirty();
  }

  public long swungAt() {
    return swungAt;
  }

  @Override
  public void setCachedState(final BlockState state) {
    if (world != null
        && getCachedState().get(GateLeverBlock.RAISED) != state.get(GateLeverBlock.RAISED)) {
      swungAt = world.getTime();
    }
    super.setCachedState(state);
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    if (gate != null) {
      nbt.putLong(GATE_KEY, gate.asLong());
    }
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    gate = nbt.contains(GATE_KEY) ? BlockPos.fromLong(nbt.getLong(GATE_KEY)) : null;
  }
}
