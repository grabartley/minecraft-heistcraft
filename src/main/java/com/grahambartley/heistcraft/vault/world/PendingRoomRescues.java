package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

public final class PendingRoomRescues extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_pending_room_rescues";
  private static final PersistentState.Type<PendingRoomRescues> TYPE =
      new PersistentState.Type<>(
          PendingRoomRescues::new, PendingRoomRescues::read, DataFixTypes.LEVEL);

  private final Map<Long, Long> sitesByChunk = new HashMap<>();

  public static void register() {
    ServerEntityEvents.ENTITY_LOAD.register(PendingRoomRescues::onLoad);
    ServerTickEvents.END_WORLD_TICK.register(PendingRoomRescues::forgetLoaded);
  }

  public static PendingRoomRescues of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public void expect(final ChunkPos chunk, final long site) {
    sitesByChunk.put(chunk.toLong(), site);
    markDirty();
  }

  public boolean isWaitingFor(final long site) {
    return sitesByChunk.containsValue(site);
  }

  public Optional<Long> siteFor(final ChunkPos chunk) {
    return Optional.ofNullable(sitesByChunk.get(chunk.toLong()));
  }

  public static void onLoad(final Entity entity, final ServerWorld world) {
    if (!(entity instanceof ItemEntity item)) {
      return;
    }
    final ChunkPos chunk = item.getChunkPos();
    of(world)
        .siteFor(chunk)
        .flatMap(key -> VaultSites.of(world).byKey(key))
        .filter(site -> inRoom(site, item))
        .ifPresent(site -> InteriorRebuild.rescue(world, site, item));
  }

  public static void forgetLoaded(final ServerWorld world) {
    final PendingRoomRescues pending = of(world);
    if (pending.sitesByChunk.isEmpty()) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    if (pending
        .sitesByChunk
        .entrySet()
        .removeIf(
            entry ->
                SiteChunks.entitiesLoaded(world, new ChunkPos(entry.getKey()))
                    || sites.byKey(entry.getValue()).isEmpty())) {
      pending.markDirty();
    }
  }

  private static boolean inRoom(final VaultSite site, final ItemEntity item) {
    return site.sockets().stream().anyMatch(socket -> socket.box().contains(item.getBlockPos()));
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    sitesByChunk.forEach((chunk, site) -> nbt.putLong(Long.toString(chunk), site));
    return nbt;
  }

  public static PendingRoomRescues read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final PendingRoomRescues loaded = new PendingRoomRescues();
    for (final String chunk : nbt.getKeys()) {
      loaded.sitesByChunk.put(Long.parseLong(chunk), nbt.getLong(chunk));
    }
    return loaded;
  }
}
