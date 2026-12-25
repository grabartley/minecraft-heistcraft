package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.passive.LoudPassives;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ThermalDrillBlockEntity extends BlockEntity {

  private static final String KEY_DOOR = "door";
  private static final String KEY_MOUNTED_BY = "mounted_by";
  private static final String KEY_SECONDS = "seconds";
  private static final String KEY_TIME_SHARE = "time_share";
  private static final double USUAL_TIME = 1.0;
  private static final int TICKS_PER_SECOND = 20;

  private BlockPos door;
  private UUID mountedBy;
  private int seconds;
  private double timeShare = USUAL_TIME;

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

  public void mountedBy(final PlayerEntity player, final BlockPos anchor) {
    mountedBy = player.getUuid();
    timeShare = LoudPassives.drillTimeLeft(player);
    door = anchor.toImmutable();
    markDirty();
  }

  public Optional<BlockPos> door() {
    return Optional.ofNullable(door);
  }

  public Optional<UUID> mountedBy() {
    return Optional.ofNullable(mountedBy);
  }

  public int seconds() {
    return seconds;
  }

  public double timeShare() {
    return timeShare;
  }

  public void advanceTo(final int updated) {
    seconds = updated;
    markDirty();
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    nbt.putInt(KEY_SECONDS, seconds);
    nbt.putDouble(KEY_TIME_SHARE, timeShare);
    if (door != null) {
      nbt.put(KEY_DOOR, NbtHelper.fromBlockPos(door));
    }
    if (mountedBy != null) {
      nbt.putUuid(KEY_MOUNTED_BY, mountedBy);
    }
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    seconds = nbt.getInt(KEY_SECONDS);
    timeShare = nbt.contains(KEY_TIME_SHARE) ? nbt.getDouble(KEY_TIME_SHARE) : USUAL_TIME;
    door = NbtHelper.toBlockPos(nbt, KEY_DOOR).orElse(null);
    mountedBy = nbt.containsUuid(KEY_MOUNTED_BY) ? nbt.getUuid(KEY_MOUNTED_BY) : null;
  }
}
