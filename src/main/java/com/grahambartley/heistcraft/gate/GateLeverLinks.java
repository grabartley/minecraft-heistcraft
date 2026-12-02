package com.grahambartley.heistcraft.gate;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class GateLeverLinks extends PersistentState {

  public static final String STORAGE_ID = "heistcraft_gate_levers";

  private static final String GATES_KEY = "gates";
  private static final String GATE_KEY = "gate";
  private static final String LEVERS_KEY = "levers";

  private static final PersistentState.Type<GateLeverLinks> TYPE =
      new PersistentState.Type<>(GateLeverLinks::new, GateLeverLinks::fromNbt, null);

  private final Map<BlockPos, Set<BlockPos>> leversByGate = new HashMap<>();

  public static GateLeverLinks of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, STORAGE_ID);
  }

  public void link(final BlockPos gate, final BlockPos lever) {
    if (leversByGate
        .computeIfAbsent(gate.toImmutable(), ignored -> new HashSet<>())
        .add(lever.toImmutable())) {
      markDirty();
    }
  }

  public void unlink(final BlockPos gate, final BlockPos lever) {
    final Set<BlockPos> levers = leversByGate.get(gate);
    if (levers != null && levers.remove(lever)) {
      if (levers.isEmpty()) {
        leversByGate.remove(gate);
      }
      markDirty();
    }
  }

  public Set<BlockPos> leversOf(final BlockPos gate) {
    return Set.copyOf(leversByGate.getOrDefault(gate, Set.of()));
  }

  @Override
  public NbtCompound writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup lookup) {
    final NbtList gates = new NbtList();
    leversByGate.forEach(
        (gate, levers) -> {
          final NbtCompound entry = new NbtCompound();
          entry.putLong(GATE_KEY, gate.asLong());
          entry.put(LEVERS_KEY, new NbtLongArray(levers.stream().map(BlockPos::asLong).toList()));
          gates.add(entry);
        });
    nbt.put(GATES_KEY, gates);
    return nbt;
  }

  public static GateLeverLinks fromNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup lookup) {
    final GateLeverLinks links = new GateLeverLinks();
    final NbtList gates = nbt.getList(GATES_KEY, NbtElement.COMPOUND_TYPE);
    for (int index = 0; index < gates.size(); index++) {
      final NbtCompound entry = gates.getCompound(index);
      final BlockPos gate = BlockPos.fromLong(entry.getLong(GATE_KEY));
      for (final long lever : entry.getLongArray(LEVERS_KEY)) {
        links.link(gate, BlockPos.fromLong(lever));
      }
    }
    links.setDirty(false);
    return links;
  }
}
