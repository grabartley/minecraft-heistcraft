package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockComponents;
import com.grahambartley.heistcraft.lock.pick.PickTarget;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class KeyholeSwitchBlockEntity extends BlockEntity implements PickTarget {

  static final String LOCK_ID_KEY = "lock_id";
  static final String LATCHED_KEY = "latched";
  static final String PULSE_ENDS_KEY = "pulse_ends";

  private UUID lockId;
  private boolean latched;
  private long pulseEnds;
  private long latchedAt = -1L;

  public KeyholeSwitchBlockEntity(final BlockPos pos, final BlockState state) {
    super(KeyholeSwitches.blockEntity(), pos, state);
  }

  public Optional<UUID> lockId() {
    return Optional.ofNullable(lockId);
  }

  public void bind(final UUID id) {
    lockId = id;
    markDirty();
  }

  @Override
  public Optional<DoorLock> asLock() {
    if (lockId == null || !(getCachedState().getBlock() instanceof KeyholeSwitchBlock block)) {
      return Optional.empty();
    }
    return Optional.of(new DoorLock(lockId, block.metal(), true));
  }

  @Override
  public boolean isPickable() {
    return ServerConfigHolder.current().switches().keyholePickingEnabled();
  }

  @Override
  public void spring(final ServerPlayerEntity picker) {
    if (getWorld() instanceof ServerWorld world) {
      KeyholeSignal.pulse(world, getPos());
    }
  }

  public boolean isLatched() {
    return latched;
  }

  public boolean flipLatch(final long now) {
    if (latchedAt == now) {
      return false;
    }
    latchedAt = now;
    latched = !latched;
    markDirty();
    return true;
  }

  public long pulseEnds() {
    return pulseEnds;
  }

  public void pulseUntil(final long tick) {
    pulseEnds = Math.max(pulseEnds, tick);
    markDirty();
  }

  @Override
  protected void readComponents(final ComponentsAccess components) {
    super.readComponents(components);
    lockId = components.get(LockComponents.lockId());
  }

  @Override
  protected void addComponents(final ComponentMap.Builder builder) {
    super.addComponents(builder);
    builder.add(LockComponents.lockId(), lockId);
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    if (lockId != null) {
      nbt.putUuid(LOCK_ID_KEY, lockId);
    }
    nbt.putBoolean(LATCHED_KEY, latched);
    nbt.putLong(PULSE_ENDS_KEY, pulseEnds);
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    lockId = nbt.containsUuid(LOCK_ID_KEY) ? nbt.getUuid(LOCK_ID_KEY) : null;
    latched = nbt.getBoolean(LATCHED_KEY);
    pulseEnds = nbt.getLong(PULSE_ENDS_KEY);
  }
}
