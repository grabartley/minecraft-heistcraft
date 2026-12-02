package com.grahambartley.heistcraft.attachment;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;

public final class PositionKeyedAttachments<A> {

  private final Long2ObjectMap<A> byPackedPos = new Long2ObjectOpenHashMap<>();

  public Optional<A> attach(final BlockPos pos, final A attachment) {
    Objects.requireNonNull(attachment, "attachment");
    return Optional.ofNullable(byPackedPos.put(pos.asLong(), attachment));
  }

  public Optional<A> get(final BlockPos pos) {
    return Optional.ofNullable(byPackedPos.get(pos.asLong()));
  }

  public boolean has(final BlockPos pos) {
    return byPackedPos.containsKey(pos.asLong());
  }

  public Optional<A> detach(final BlockPos pos) {
    return Optional.ofNullable(byPackedPos.remove(pos.asLong()));
  }

  public int size() {
    return byPackedPos.size();
  }

  public boolean isEmpty() {
    return byPackedPos.isEmpty();
  }

  public void clear() {
    byPackedPos.clear();
  }

  public Map<BlockPos, A> snapshot() {
    final Map<BlockPos, A> copy = new LinkedHashMap<>(byPackedPos.size());
    byPackedPos.forEach(
        (packedPos, attachment) -> copy.put(BlockPos.fromLong(packedPos), attachment));
    return Collections.unmodifiableMap(copy);
  }
}
