package com.grahambartley.moredoors.network;

import com.grahambartley.moredoors.structure.DoorSwing;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorSwingBroadcaster {

  private static final DoorSwingBroadcaster SHARED = playNetworking();

  private final BiFunction<ServerWorld, BlockPos, Collection<ServerPlayerEntity>> watchersOf;
  private final BiConsumer<ServerPlayerEntity, DoorSwingPayload> sender;
  private final Set<Consumer<DoorSwing>> listeners = new CopyOnWriteArraySet<>();

  public DoorSwingBroadcaster(
      final BiFunction<ServerWorld, BlockPos, Collection<ServerPlayerEntity>> watchersOf,
      final BiConsumer<ServerPlayerEntity, DoorSwingPayload> sender) {
    this.watchersOf = watchersOf;
    this.sender = sender;
  }

  public static DoorSwingBroadcaster playNetworking() {
    return new DoorSwingBroadcaster(
        PlayerLookup::tracking,
        (player, payload) -> {
          if (ServerPlayNetworking.canSend(player, DoorSwingPayload.ID)) {
            ServerPlayNetworking.send(player, payload);
          }
        });
  }

  public static DoorSwingBroadcaster shared() {
    return SHARED;
  }

  public Listening listen(final Consumer<DoorSwing> listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  public void swung(final ServerWorld world, final DoorSwing swing) {
    if (swing.isEmpty()) {
      return;
    }
    listeners.forEach(listener -> listener.accept(swing));
    final DoorSwingPayload payload = new DoorSwingPayload(swing);
    for (final ServerPlayerEntity player : watchersOf.apply(world, swing.key())) {
      sender.accept(player, payload);
    }
  }

  @FunctionalInterface
  public interface Listening extends AutoCloseable {
    @Override
    void close();
  }
}
