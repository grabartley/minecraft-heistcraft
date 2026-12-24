package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Position;
import net.minecraft.world.PersistentState;

public final class VillageRecords extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_villages";
  private static final String KEY = "villages";
  private static final Codec<List<VillageRecord>> CODEC = VillageRecord.CODEC.listOf();

  private static final PersistentState.Type<VillageRecords> TYPE =
      new PersistentState.Type<>(VillageRecords::new, VillageRecords::read, DataFixTypes.LEVEL);

  private final Map<Long, VillageRecord> villages = new HashMap<>();

  public static VillageRecords of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public Collection<VillageRecord> all() {
    return List.copyOf(villages.values());
  }

  public VillageRecord of(final Village village) {
    return villages.getOrDefault(village.key(), VillageRecord.of(village));
  }

  public VillageRecord change(final Village village, final UnaryOperator<VillageRecord> change) {
    final VillageRecord before = of(village);
    final VillageRecord after = change.apply(before);
    if (!after.equals(before)) {
      if (after.isBlank()) {
        villages.remove(village.key());
      } else {
        villages.put(village.key(), after);
      }
      markDirty();
    }
    return after;
  }

  public int grudgeAt(final Position pos, final UUID player) {
    int most = 0;
    for (final VillageRecord record : villages.values()) {
      final int grudge = record.against(player).value();
      if (grudge > most && record.village().owns(pos)) {
        most = grudge;
      }
    }
    return most;
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    CODEC
        .encodeStart(NbtOps.INSTANCE, List.copyOf(villages.values()))
        .resultOrPartial(
            problem -> HeistCraft.LOGGER.error("Village grudges not saved: {}", problem))
        .ifPresent(saved -> nbt.put(KEY, saved));
    return nbt;
  }

  public static VillageRecords read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final VillageRecords loaded = new VillageRecords();
    CODEC
        .parse(NbtOps.INSTANCE, nbt.get(KEY))
        .resultOrPartial(problem -> HeistCraft.LOGGER.error("Village grudges lost: {}", problem))
        .ifPresent(
            saved -> saved.forEach(record -> loaded.villages.put(record.village().key(), record)));
    return loaded;
  }
}
