package com.grahambartley.moredoors.vault.site;

import com.grahambartley.moredoors.MoreDoors;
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
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.PersistentState;

public final class VaultSites extends PersistentState {

  private static final String SAVED_DATA_ID = MoreDoors.MOD_ID + "_vault_sites";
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

  public Collection<VaultSite> all() {
    return List.copyOf(sites.values());
  }

  public Optional<VaultSite> byKey(final long key) {
    return Optional.ofNullable(sites.get(key));
  }

  public Optional<VaultSite> at(final BlockPos pos) {
    return near(pos).stream().filter(site -> site.contains(pos)).findFirst();
  }

  public boolean warded(final BlockPos pos) {
    return !byChunk.isEmpty() && near(pos).stream().anyMatch(site -> site.warded(pos));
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

  private List<VaultSite> near(final BlockPos pos) {
    final List<Long> keys =
        byChunk.get(
            ChunkPos.toLong(
                ChunkSectionPos.getSectionCoord(pos.getX()),
                ChunkSectionPos.getSectionCoord(pos.getZ())));
    return keys == null ? List.of() : keys.stream().map(sites::get).toList();
  }

  private void unindex(final VaultSite site) {
    chunksOf(site.bounds())
        .forEach(chunk -> byChunk.get(chunk.longValue()).remove((Long) site.key()));
  }

  private void index(final VaultSite site) {
    chunksOf(site.bounds())
        .forEach(
            chunk ->
                byChunk
                    .computeIfAbsent(chunk.longValue(), ignored -> new ArrayList<>())
                    .add(site.key()));
  }

  private static List<Long> chunksOf(final BlockBox box) {
    final List<Long> chunks = new ArrayList<>();
    for (int x = box.getMinX() >> 4; x <= box.getMaxX() >> 4; x++) {
      for (int z = box.getMinZ() >> 4; z <= box.getMaxZ() >> 4; z++) {
        chunks.add(ChunkPos.toLong(x, z));
      }
    }
    return chunks;
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final NbtList list = new NbtList();
    for (final VaultSite site : sites.values()) {
      VaultSite.CODEC.encodeStart(NbtOps.INSTANCE, site).result().ifPresent(list::add);
    }
    nbt.put(KEY_SITES, list);
    nbt.putLongArray(KEY_SCANNED, scanned.toLongArray());
    return nbt;
  }

  public static VaultSites read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final VaultSites loaded = new VaultSites();
    final NbtList list = nbt.getList(KEY_SITES, NbtElement.COMPOUND_TYPE);
    for (final NbtElement element : list) {
      VaultSite.CODEC.parse(NbtOps.INSTANCE, element).result().ifPresent(loaded::put);
    }
    for (final long chunk : nbt.getLongArray(KEY_SCANNED)) {
      loaded.scanned.add(chunk);
    }
    return loaded;
  }
}
