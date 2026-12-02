package com.grahambartley.heistcraft.attachment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record DoorAttachmentBinding<A>(
    DoorAttachmentType<A> type, DoorAttachmentListener<A> listener) {

  public DoorAttachmentBinding {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(listener, "listener");
  }

  public void removeAt(
      final DoorAttachmentStore<A> store,
      final ServerWorld world,
      final BlockPos pos,
      final BlockState removed,
      final DoorRemovalCause cause) {
    store
        .detach(pos)
        .ifPresent(attachment -> listener.onRemoved(world, pos, removed, attachment, cause));
  }

  public void moveAll(
      final DoorAttachmentStore<A> store,
      final ServerWorld world,
      final List<BlockPos> positions,
      final Direction direction) {
    final List<BlockPos> vacated = new ArrayList<>();
    final Map<BlockPos, A> inFlight = new LinkedHashMap<>();
    for (final BlockPos pos : positions) {
      store
          .detach(pos)
          .ifPresent(
              attachment -> {
                vacated.add(pos);
                inFlight.put(pos.offset(direction), attachment);
              });
    }
    inFlight.forEach(store::attach);
    for (final BlockPos from : vacated) {
      if (!inFlight.containsKey(from)) {
        listener.onVacated(world, from);
      }
    }
    inFlight.forEach((to, attachment) -> listener.onLanded(world, to, attachment));
  }
}
