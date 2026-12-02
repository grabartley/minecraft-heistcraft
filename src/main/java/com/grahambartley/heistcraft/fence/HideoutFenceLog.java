package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public final class HideoutFenceLog extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_hideout_fences";
  private static final String KEY_LEDGERS = "ledgers";
  private static final PersistentState.Type<HideoutFenceLog> TYPE =
      new PersistentState.Type<>(HideoutFenceLog::new, HideoutFenceLog::read, DataFixTypes.LEVEL);

  private final Set<Long> ledgers = new HashSet<>();

  public static HideoutFenceLog of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public boolean claim(final long ledger) {
    final boolean first = ledgers.add(ledger);
    if (first) {
      markDirty();
    }
    return first;
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    nbt.putLongArray(KEY_LEDGERS, ledgers.stream().mapToLong(Long::longValue).toArray());
    return nbt;
  }

  private static HideoutFenceLog read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final HideoutFenceLog loaded = new HideoutFenceLog();
    Arrays.stream(nbt.getLongArray(KEY_LEDGERS)).forEach(loaded.ledgers::add);
    return loaded;
  }
}
