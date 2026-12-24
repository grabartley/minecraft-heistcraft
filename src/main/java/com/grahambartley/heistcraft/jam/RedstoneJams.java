package com.grahambartley.heistcraft.jam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class RedstoneJams {

  private static final Map<RegistryKey<World>, JamFields> JAMMED = new ConcurrentHashMap<>();
  private static final Map<RegistryKey<World>, List<LitLamps>> WATCHED = new ConcurrentHashMap<>();

  private RedstoneJams() {}

  public static void register() {
    ServerWorldEvents.LOAD.register((server, world) -> remember(world, JamFields.of(world)));
    ServerWorldEvents.UNLOAD.register((server, world) -> forget(world));
    ServerTickEvents.END_WORLD_TICK.register(RedstoneJams::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          JAMMED.clear();
          WATCHED.clear();
        });
  }

  public static boolean jammed(final BlockView view, final BlockPos pos) {
    return ticksLeft(view, pos) > 0L;
  }

  public static int powerLeft(
      final BlockView view, final BlockPos pos, final Direction direction, final int power) {
    return power > 0
            && !JAMMED.isEmpty()
            && (jammed(view, pos) || jammed(view, pos.offset(direction.getOpposite())))
        ? 0
        : power;
  }

  public static long ticksLeft(final BlockView view, final BlockPos pos) {
    if (JAMMED.isEmpty() || !(view instanceof ServerWorld world)) {
      return 0L;
    }
    final JamFields fields = JAMMED.get(world.getRegistryKey());
    return fields == null ? 0L : fields.left(pos, world.getTime());
  }

  public static void start(
      final ServerWorld world,
      final BlockPos centre,
      final int ticks,
      final Optional<UUID> jammer) {
    final JamField field = new JamField(centre, world.getTime() + ticks);
    WATCHED
        .computeIfAbsent(world.getRegistryKey(), key -> new ArrayList<>())
        .add(LitLamps.within(world, field, world.getTime(), jammer));
    final JamFields fields = JamFields.of(world);
    fields.add(field);
    remember(world, fields);
    settle(world, field);
  }

  private static void remember(final ServerWorld world, final JamFields fields) {
    if (!fields.isEmpty()) {
      JAMMED.put(world.getRegistryKey(), fields);
    }
  }

  private static void forget(final ServerWorld world) {
    JAMMED.remove(world.getRegistryKey());
    WATCHED.remove(world.getRegistryKey());
  }

  private static void tick(final ServerWorld world) {
    watchLamps(world);
    final JamFields fields = JAMMED.get(world.getRegistryKey());
    if (fields == null) {
      return;
    }
    for (final JamField field : fields.all()) {
      if (!field.active(world.getTime()) && loaded(world, field.boxItFeeds())) {
        fields.remove(field);
        settle(world, field);
      }
    }
    if (fields.isEmpty()) {
      JAMMED.remove(world.getRegistryKey());
    }
  }

  private static void watchLamps(final ServerWorld world) {
    final List<LitLamps> watched = WATCHED.get(world.getRegistryKey());
    if (watched == null) {
      return;
    }
    for (final LitLamps lamps : List.copyOf(watched)) {
      lamps
          .goneOut(world)
          .forEach(lamp -> JamEvents.LAMP_OUT.invoker().onLampOut(world, lamp, lamps.jammer()));
    }
    watched.removeIf(lamps -> lamps.done(world.getTime()));
    if (watched.isEmpty()) {
      WATCHED.remove(world.getRegistryKey());
    }
  }

  private static boolean loaded(final ServerWorld world, final BlockBox box) {
    return world.isRegionLoaded(
        box.getMinX(), box.getMinY(), box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ());
  }

  private static void settle(final ServerWorld world, final JamField field) {
    JamEvents.CHANGED.invoker().onFieldChanged(world, field);
    for (final BlockPos pos :
        BlockPos.stream(field.boxItFeeds()).map(BlockPos::toImmutable).toList()) {
      if (world.isChunkLoaded(pos)) {
        final BlockState state = world.getBlockState(pos);
        if (!state.isAir()) {
          world.updateNeighbor(state, pos, state.getBlock(), pos, false);
        }
      }
    }
  }
}
