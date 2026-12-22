package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.VaultTypes;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

public final class VaultSites extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_vault_sites";
  private static final String KEY_SITES = "sites";
  private static final String KEY_SCANNED = "scanned";

  private static final PersistentState.Type<VaultSites> TYPE =
      new PersistentState.Type<>(VaultSites::new, VaultSites::read, DataFixTypes.LEVEL);

  private final Map<Long, VaultSite> sites = new HashMap<>();
  private final Long2ObjectOpenHashMap<List<Long>> byChunk = new Long2ObjectOpenHashMap<>();
  private final LongOpenHashSet scanned = new LongOpenHashSet();

  public static VaultSites of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public boolean isEmpty() {
    return sites.isEmpty();
  }

  public Collection<VaultSite> all() {
    return List.copyOf(sites.values());
  }

  public List<VaultSite> active() {
    return sites.values().stream().filter(VaultSite::active).toList();
  }

  public Optional<VaultSite> activeByKey(final long key) {
    return byKey(key).filter(VaultSite::active);
  }

  public Optional<VaultSite> activeAt(final BlockPos pos) {
    return at(pos).filter(VaultSite::active);
  }

  public VaultSite latest(final VaultSite site) {
    return byKey(site.key()).orElse(site);
  }

  public Optional<VaultSite> byKey(final long key) {
    return Optional.ofNullable(sites.get(key));
  }

  public Optional<VaultSite> at(final BlockPos pos) {
    return inChunk(new ChunkPos(pos)).stream().filter(site -> site.contains(pos)).findFirst();
  }

  public List<VaultSite> inChunk(final ChunkPos chunk) {
    final List<Long> keys = byChunk.get(chunk.toLong());
    return keys == null ? List.of() : keys.stream().map(sites::get).toList();
  }

  public boolean warded(final BlockPos pos) {
    return wardAt(pos).isPresent();
  }

  public Optional<VaultSite> wardAt(final BlockPos pos) {
    if (byChunk.isEmpty()) {
      return Optional.empty();
    }
    return inChunk(new ChunkPos(pos)).stream().filter(site -> site.warded(pos)).findFirst();
  }

  public boolean scanned(final long chunk) {
    return scanned.contains(chunk);
  }

  public void markScanned(final long chunk) {
    scanned.add(chunk);
    markDirty();
  }

  public void put(final VaultSite site) {
    final VaultSite replaced = sites.put(site.key(), site);
    if (replaced != null) {
      unindex(replaced);
    }
    index(site);
    markDirty();
  }

  public VaultSite update(final long key, final UnaryOperator<VaultSite> change) {
    final VaultSite updated = change.apply(sites.get(key));
    sites.put(key, updated);
    markDirty();
    return updated;
  }

  public VaultSite updateRun(final long key, final UnaryOperator<VaultRun> change) {
    return update(key, site -> site.withRun(change.apply(site.run())));
  }

  public void remove(final long key) {
    final VaultSite removed = sites.remove(key);
    if (removed != null) {
      unindex(removed);
      markDirty();
    }
  }

  private void unindex(final VaultSite site) {
    SiteChunks.of(site.bounds())
        .forEach(chunk -> byChunk.get(chunk.longValue()).remove((Long) site.key()));
  }

  private void index(final VaultSite site) {
    SiteChunks.of(site.bounds())
        .forEach(
            chunk ->
                byChunk
                    .computeIfAbsent(chunk.longValue(), ignored -> new ArrayList<>())
                    .add(site.key()));
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final NbtList list = new NbtList();
    for (final VaultSite site : sites.values()) {
      VaultSite.CODEC
          .encodeStart(NbtOps.INSTANCE, site)
          .resultOrPartial(problem -> HeistCraft.LOGGER.error("Vault site not saved: {}", problem))
          .ifPresent(list::add);
    }
    nbt.put(KEY_SITES, list);
    nbt.putLongArray(KEY_SCANNED, scanned.toLongArray());
    return nbt;
  }

  private static boolean hasItsType(
      final RegistryWrapper.WrapperLookup registries, final VaultSite site) {
    if (VaultTypes.exists(registries, site.type())) {
      return true;
    }
    HeistCraft.LOGGER.error("Vault site lost: no vault type is named {}", site.type().getValue());
    return false;
  }

  public static VaultSites read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final VaultSites loaded = new VaultSites();
    final NbtList list = nbt.getList(KEY_SITES, NbtElement.COMPOUND_TYPE);
    for (final NbtElement element : list) {
      VaultSite.CODEC
          .parse(NbtOps.INSTANCE, element)
          .resultOrPartial(problem -> HeistCraft.LOGGER.error("Vault site lost: {}", problem))
          .filter(site -> hasItsType(registries, site))
          .ifPresent(loaded::put);
    }
    for (final long chunk : nbt.getLongArray(KEY_SCANNED)) {
      loaded.scanned.add(chunk);
    }
    return loaded;
  }
}
