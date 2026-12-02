package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public final class VaultRestores extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_vault_restores";
  private static final String KEY_JOBS = "jobs";
  private static final PersistentState.Type<VaultRestores> TYPE =
      new PersistentState.Type<>(VaultRestores::new, VaultRestores::read, DataFixTypes.LEVEL);

  private final Map<Long, RestoreJob> jobs = new LinkedHashMap<>();

  public static VaultRestores of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public List<RestoreJob> jobs() {
    return List.copyOf(jobs.values());
  }

  public void start(final RestoreJob job) {
    jobs.merge(job.site(), job, RestoreJob::joinedWith);
    markDirty();
  }

  public void save(final RestoreJob job) {
    if (job.isDone()) {
      jobs.remove(job.site());
    } else {
      jobs.put(job.site(), job);
    }
    markDirty();
  }

  public void drop(final long site) {
    jobs.remove(site);
    markDirty();
  }

  public boolean isRunning(final long site) {
    return jobs.containsKey(site);
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final NbtList list = new NbtList();
    for (final RestoreJob job : jobs.values()) {
      RestoreJob.CODEC.encodeStart(NbtOps.INSTANCE, job).result().ifPresent(list::add);
    }
    nbt.put(KEY_JOBS, list);
    return nbt;
  }

  public static VaultRestores read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final VaultRestores loaded = new VaultRestores();
    for (final NbtElement element : nbt.getList(KEY_JOBS, NbtElement.COMPOUND_TYPE)) {
      RestoreJob.CODEC
          .parse(NbtOps.INSTANCE, element)
          .result()
          .ifPresent(job -> loaded.jobs.put(job.site(), job));
    }
    return loaded;
  }
}
