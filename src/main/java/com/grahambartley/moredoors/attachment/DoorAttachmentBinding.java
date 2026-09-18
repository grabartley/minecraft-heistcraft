package com.grahambartley.moredoors.attachment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
      final DoorRemovalCause cause) {
    store.detach(pos).ifPresent(attachment -> listener.onRemoved(world, pos, attachment, cause));
  }

  public void moveAll(
      final DoorAttachmentStore<A> store,
      final ServerWorld world,
      final List<BlockPos> positions,
      final Direction direction) {
    final Map<BlockPos, BlockPos> travelled = new LinkedHashMap<>();
    final Map<BlockPos, A> inFlight = new LinkedHashMap<>();
    for (final BlockPos pos : positions) {
      store
          .detach(pos)
          .ifPresent(
              attachment -> {
                final BlockPos landing = pos.offset(direction);
                travelled.put(pos, landing);
                inFlight.put(landing, attachment);
              });
    }
    inFlight.forEach(store::attach);
    travelled.forEach((from, to) -> listener.onMoved(world, from, to, inFlight.get(to)));
  }
}
