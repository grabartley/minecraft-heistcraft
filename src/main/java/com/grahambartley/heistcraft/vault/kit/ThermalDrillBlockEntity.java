package com.grahambartley.heistcraft.vault.kit;

import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ThermalDrillBlockEntity extends BlockEntity {

  private static final String KEY_DOOR = "door";
  private static final String KEY_SECONDS = "seconds";
  private static final int TICKS_PER_SECOND = 20;

  private BlockPos door;
  private int seconds;

  public ThermalDrillBlockEntity(final BlockPos pos, final BlockState state) {
    super(VaultKit.drillBlockEntity(), pos, state);
  }

  public static void tick(
      final World world,
      final BlockPos pos,
      final BlockState state,
      final ThermalDrillBlockEntity drill) {
    if (world instanceof ServerWorld server && world.getTime() % TICKS_PER_SECOND == 0) {
      ThermalDrilling.second(server, drill);
    }
  }

  public void aimAt(final BlockPos anchor) {
    door = anchor.toImmutable();
    markDirty();
  }

  public Optional<BlockPos> door() {
    return Optional.ofNullable(door);
  }

  public int seconds() {
    return seconds;
  }

  public void advanceTo(final int updated) {
    seconds = updated;
    markDirty();
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    nbt.putInt(KEY_SECONDS, seconds);
    if (door != null) {
      nbt.put(KEY_DOOR, NbtHelper.fromBlockPos(door));
    }
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    seconds = nbt.getInt(KEY_SECONDS);
    door = NbtHelper.toBlockPos(nbt, KEY_DOOR).orElse(null);
  }
}
