package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Uuids;
import net.minecraft.world.PersistentState;

public final class CoverLedger extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_cover";
  private static final String KEY_COVERS = "covers";
  private static final Codec<List<Line>> LINES = Line.CODEC.listOf();

  private static final PersistentState.Type<CoverLedger> TYPE =
      new PersistentState.Type<>(CoverLedger::new, CoverLedger::read, DataFixTypes.LEVEL);

  private final Map<Visit, PlayerCover> covers = new HashMap<>();

  public static CoverLedger of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public PlayerCover cover(final long site, final UUID player) {
    return covers.getOrDefault(new Visit(site, player), PlayerCover.CLEAR);
  }

  public PlayerCover update(
      final long site, final UUID player, final UnaryOperator<PlayerCover> change) {
    final Visit visit = new Visit(site, player);
    final PlayerCover before = covers.getOrDefault(visit, PlayerCover.CLEAR);
    final PlayerCover after = change.apply(before);
    if (after.equals(before)) {
      return after;
    }
    if (after.isClear()) {
      covers.remove(visit);
    } else {
      covers.put(visit, after);
    }
    markDirty();
    return after;
  }

  public void coolAllBut(final long site, final Set<UUID> watched) {
    for (final Visit visit : List.copyOf(covers.keySet())) {
      if (visit.site() == site && !watched.contains(visit.player())) {
        update(
            site,
            visit.player(),
            cover -> cover.withSuspicion(SuspicionRules.fallen(cover.suspicionTenths())));
      }
    }
  }

  public void clear(final long site) {
    if (covers.keySet().removeIf(visit -> visit.site() == site)) {
      markDirty();
    }
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final List<Line> lines = new ArrayList<>();
    covers.forEach((visit, cover) -> lines.add(new Line(visit.site(), visit.player(), cover)));
    LINES.encodeStart(NbtOps.INSTANCE, lines).result().ifPresent(list -> nbt.put(KEY_COVERS, list));
    return nbt;
  }

  static CoverLedger read(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final CoverLedger ledger = new CoverLedger();
    LINES
        .parse(NbtOps.INSTANCE, nbt.get(KEY_COVERS))
        .result()
        .orElse(List.of())
        .forEach(line -> ledger.covers.put(new Visit(line.site(), line.player()), line.cover()));
    return ledger;
  }

  private record Visit(long site, UUID player) {}

  private record Line(long site, UUID player, PlayerCover cover) {

    private static final Codec<Line> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.LONG.fieldOf("site").forGetter(Line::site),
                        Uuids.CODEC.fieldOf("player").forGetter(Line::player),
                        PlayerCover.CODEC.fieldOf("cover").forGetter(Line::cover))
                    .apply(instance, Line::new));
  }
}
