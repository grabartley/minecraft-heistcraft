package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public final class VaultRetirements extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_vault_retirements";
  private static final String KEY_JOBS = "jobs";
  private static final PersistentState.Type<VaultRetirements> TYPE =
      new PersistentState.Type<>(VaultRetirements::new, VaultRetirements::read, DataFixTypes.LEVEL);

  private final Map<Long, RetirementJob> jobs = new LinkedHashMap<>();

  public static VaultRetirements of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public Optional<RetirementJob> next() {
    return jobs.values().stream().findFirst();
  }

  public void save(final RetirementJob job) {
    if (job.isDone()) {
      jobs.remove(job.site());
    } else {
      jobs.put(job.site(), job);
    }
    markDirty();
  }

  public boolean isRunning(final long site) {
    return jobs.containsKey(site);
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final NbtList list = new NbtList();
    for (final RetirementJob job : jobs.values()) {
      RetirementJob.CODEC.encodeStart(NbtOps.INSTANCE, job).result().ifPresent(list::add);
    }
    nbt.put(KEY_JOBS, list);
    return nbt;
  }

  private static VaultRetirements read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final VaultRetirements loaded = new VaultRetirements();
    for (final NbtElement element : nbt.getList(KEY_JOBS, NbtElement.COMPOUND_TYPE)) {
      RetirementJob.CODEC
          .parse(NbtOps.INSTANCE, element)
          .result()
          .ifPresent(job -> loaded.jobs.put(job.site(), job));
    }
    return loaded;
  }
}
