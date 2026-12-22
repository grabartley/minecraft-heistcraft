package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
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

  private final Set<Visit> burned = new HashSet<>();

  public static CoverLedger of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public boolean burned(final long site, final UUID player) {
    return burned.contains(new Visit(site, player));
  }

  public void burn(final long site, final UUID player) {
    if (burned.add(new Visit(site, player))) {
      markDirty();
    }
  }

  public void clear(final long site) {
    if (burned.removeIf(visit -> visit.site() == site)) {
      markDirty();
    }
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final List<Line> lines =
        burned.stream().map(visit -> new Line(visit.site(), visit.player(), true)).toList();
    LINES.encodeStart(NbtOps.INSTANCE, lines).result().ifPresent(list -> nbt.put(KEY_COVERS, list));
    return nbt;
  }

  static CoverLedger read(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final CoverLedger ledger = new CoverLedger();
    LINES.parse(NbtOps.INSTANCE, nbt.get(KEY_COVERS)).result().orElse(List.of()).stream()
        .filter(Line::burned)
        .forEach(line -> ledger.burned.add(new Visit(line.site(), line.player())));
    return ledger;
  }

  private record Visit(long site, UUID player) {}

  private record Line(long site, UUID player, boolean burned) {

    private static final Codec<Boolean> COVER =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(Codec.BOOL.optionalFieldOf("burned", false).forGetter(value -> value))
                    .apply(instance, value -> value));

    private static final Codec<Line> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.LONG.fieldOf("site").forGetter(Line::site),
                        Uuids.CODEC.fieldOf("player").forGetter(Line::player),
                        COVER.fieldOf("cover").forGetter(Line::burned))
                    .apply(instance, Line::new));
  }
}
