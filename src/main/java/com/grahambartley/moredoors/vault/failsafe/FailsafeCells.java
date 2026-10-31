package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.MoreDoors;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.block.BlockState;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class FailsafeCells extends PersistentState {

  private static final String SAVED_DATA_ID = MoreDoors.MOD_ID + "_vault_failsafe_cells";
  private static final String KEY_SITES = "sites";
  private static final String KEY_SITE = "site";
  private static final String KEY_FLUIDS = "fluids";
  private static final String KEY_FLOORS = "floors";
  private static final String KEY_POS = "pos";
  private static final String KEY_STATE = "state";

  private static final PersistentState.Type<FailsafeCells> TYPE =
      new PersistentState.Type<>(FailsafeCells::new, FailsafeCells::read, DataFixTypes.LEVEL);

  private final Map<Long, LongOpenHashSet> fluids = new HashMap<>();
  private final Map<Long, Map<Long, BlockState>> floors = new HashMap<>();

  public static FailsafeCells of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public boolean remembersFluids(final long site) {
    return fluids.containsKey(site);
  }

  public void rememberFluids(final long site, final List<BlockPos> standing) {
    final LongOpenHashSet remembered = new LongOpenHashSet();
    standing.forEach(pos -> remembered.add(pos.asLong()));
    fluids.put(site, remembered);
    markDirty();
  }

  public Optional<Set<BlockPos>> takeFluids(final long site) {
    final LongOpenHashSet taken = fluids.remove(site);
    markDirty();
    return Optional.ofNullable(taken)
        .map(cells -> cells.longStream().mapToObj(BlockPos::fromLong).collect(Collectors.toSet()));
  }

  public void addFloor(final long site, final BlockPos pos, final BlockState state) {
    floors.computeIfAbsent(site, ignored -> new HashMap<>()).put(pos.asLong(), state);
    markDirty();
  }

  public Map<BlockPos, BlockState> takeFloors(final long site) {
    final Map<Long, BlockState> taken = floors.remove(site);
    markDirty();
    final Map<BlockPos, BlockState> restored = new HashMap<>();
    if (taken != null) {
      taken.forEach((pos, state) -> restored.put(BlockPos.fromLong(pos), state));
    }
    return restored;
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final NbtList sites = new NbtList();
    final Set<Long> keys = new HashSet<>(fluids.keySet());
    keys.addAll(floors.keySet());
    for (final long key : keys) {
      final NbtCompound site = new NbtCompound();
      site.putLong(KEY_SITE, key);
      if (fluids.containsKey(key)) {
        site.putLongArray(KEY_FLUIDS, fluids.get(key).toLongArray());
      }
      final NbtList cells = new NbtList();
      floors
          .getOrDefault(key, Map.of())
          .forEach(
              (pos, state) ->
                  BlockState.CODEC
                      .encodeStart(NbtOps.INSTANCE, state)
                      .result()
                      .ifPresent(
                          encoded -> {
                            final NbtCompound cell = new NbtCompound();
                            cell.putLong(KEY_POS, pos);
                            cell.put(KEY_STATE, encoded);
                            cells.add(cell);
                          }));
      site.put(KEY_FLOORS, cells);
      sites.add(site);
    }
    nbt.put(KEY_SITES, sites);
    return nbt;
  }

  private static FailsafeCells read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final FailsafeCells loaded = new FailsafeCells();
    for (final NbtElement element : nbt.getList(KEY_SITES, NbtElement.COMPOUND_TYPE)) {
      final NbtCompound site = (NbtCompound) element;
      final long key = site.getLong(KEY_SITE);
      if (site.contains(KEY_FLUIDS)) {
        loaded.fluids.put(key, new LongOpenHashSet(site.getLongArray(KEY_FLUIDS)));
      }
      for (final NbtElement floor : site.getList(KEY_FLOORS, NbtElement.COMPOUND_TYPE)) {
        final NbtCompound cell = (NbtCompound) floor;
        BlockState.CODEC
            .parse(NbtOps.INSTANCE, cell.get(KEY_STATE))
            .result()
            .ifPresent(
                state ->
                    loaded
                        .floors
                        .computeIfAbsent(key, ignored -> new HashMap<>())
                        .put(cell.getLong(KEY_POS), state));
      }
    }
    return loaded;
  }
}
