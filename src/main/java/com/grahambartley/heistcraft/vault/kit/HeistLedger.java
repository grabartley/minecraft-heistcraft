package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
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
import net.minecraft.util.Uuids;
import net.minecraft.world.PersistentState;

public final class HeistLedger extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_heist_ledger";
  private static final String KEY_RUNS = "runs";
  private static final Codec<List<Line>> LINES = Line.CODEC.listOf();

  private static final PersistentState.Type<HeistLedger> TYPE =
      new PersistentState.Type<>(HeistLedger::new, HeistLedger::read, DataFixTypes.LEVEL);

  private final Map<Visit, HeistTally> runs = new HashMap<>();

  public static HeistLedger of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public HeistTally tally(final long site, final UUID player) {
    return runs.getOrDefault(new Visit(site, player), HeistTally.NEW);
  }

  public HeistTally update(
      final long site, final UUID player, final UnaryOperator<HeistTally> change) {
    final HeistTally updated = change.apply(tally(site, player));
    runs.put(new Visit(site, player), updated);
    markDirty();
    return updated;
  }

  public void close(final long site, final UUID player) {
    if (runs.remove(new Visit(site, player)) != null) {
      markDirty();
    }
  }

  public void closeAll(final long site) {
    if (runs.keySet().removeIf(visit -> visit.site() == site)) {
      markDirty();
    }
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final List<Line> lines = new ArrayList<>();
    runs.forEach((visit, tally) -> lines.add(new Line(visit.site(), visit.player(), tally)));
    LINES.encodeStart(NbtOps.INSTANCE, lines).result().ifPresent(list -> nbt.put(KEY_RUNS, list));
    return nbt;
  }

  private static HeistLedger read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final HeistLedger ledger = new HeistLedger();
    LINES
        .parse(NbtOps.INSTANCE, nbt.get(KEY_RUNS))
        .result()
        .orElse(List.of())
        .forEach(line -> ledger.runs.put(new Visit(line.site(), line.player()), line.tally()));
    return ledger;
  }

  private record Visit(long site, UUID player) {}

  private record Line(long site, UUID player, HeistTally tally) {

    private static final Codec<Line> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.LONG.fieldOf("site").forGetter(Line::site),
                        Uuids.CODEC.fieldOf("player").forGetter(Line::player),
                        HeistTally.CODEC.fieldOf("tally").forGetter(Line::tally))
                    .apply(instance, Line::new));
  }
}
