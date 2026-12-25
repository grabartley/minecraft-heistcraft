package com.grahambartley.heistcraft.wanted;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Uuids;
import net.minecraft.world.PersistentState;

public final class WantedRecords extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_wanted";
  private static final String KEY = "wanted";

  private static final PersistentState.Type<WantedRecords> TYPE =
      new PersistentState.Type<>(WantedRecords::new, WantedRecords::read, DataFixTypes.LEVEL);

  private final Map<UUID, WantedRecord> players = new HashMap<>();
  private final Map<UUID, BountyParty> parties = new HashMap<>();

  public static WantedRecords of(final MinecraftServer server) {
    return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public WantedRecord of(final UUID player) {
    return players.getOrDefault(player, WantedRecord.CLEAN);
  }

  public Set<UUID> wanted() {
    return Set.copyOf(players.keySet());
  }

  public WantedRecord change(final UUID player, final UnaryOperator<WantedRecord> change) {
    final WantedRecord before = of(player);
    final WantedRecord after = change.apply(before);
    if (!after.equals(before)) {
      if (after.level() == WantedRecord.NONE) {
        players.remove(player);
      } else {
        players.put(player, after);
      }
      markDirty();
    }
    return after;
  }

  public List<BountyParty> parties() {
    return List.copyOf(parties.values());
  }

  public boolean isHunting(final UUID party) {
    return parties.containsKey(party);
  }

  public boolean isHuntedByAParty(final UUID player) {
    return parties.values().stream().anyMatch(party -> party.target().equals(player));
  }

  public void keep(final BountyParty party) {
    if (!party.equals(parties.put(party.id(), party))) {
      markDirty();
    }
  }

  public void disband(final UUID party) {
    if (parties.remove(party) != null) {
      markDirty();
    }
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    Saved.CODEC
        .encodeStart(NbtOps.INSTANCE, new Saved(players, parties()))
        .resultOrPartial(problem -> HeistCraft.LOGGER.error("Wanted levels not saved: {}", problem))
        .ifPresent(saved -> nbt.put(KEY, saved));
    return nbt;
  }

  public static WantedRecords read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final WantedRecords loaded = new WantedRecords();
    Saved.CODEC
        .parse(NbtOps.INSTANCE, nbt.getCompound(KEY))
        .resultOrPartial(problem -> HeistCraft.LOGGER.error("Wanted levels lost: {}", problem))
        .ifPresent(
            saved -> {
              loaded.players.putAll(saved.players());
              saved.parties().forEach(party -> loaded.parties.put(party.id(), party));
            });
    return loaded;
  }

  private record Saved(Map<UUID, WantedRecord> players, List<BountyParty> parties) {

    private static final Codec<Saved> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.unboundedMap(Uuids.STRING_CODEC, WantedRecord.CODEC)
                            .fieldOf("players")
                            .forGetter(Saved::players),
                        BountyParty.CODEC.listOf().fieldOf("parties").forGetter(Saved::parties))
                    .apply(instance, Saved::new));
  }
}
